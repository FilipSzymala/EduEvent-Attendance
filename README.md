# Moduł Powiadomień (`pl.io.notifications`)

Moduł odpowiedzialny za tworzenie, przechowywanie i udostępnianie powiadomień dla użytkowników systemu EduEvent oraz wysyłanie automatycznych przypomnień o nadchodzących wydarzeniach.

## Struktura pakietów

* `pl.io.notifications.api` - publiczne kontrakty integracyjne (`NotificationSender`, `EventProvider`, `Event`, `StubEventProvider`).
* `pl.io.notifications.model` - encja JPA `Notification` (tabela `notifications`) oraz enum `NotificationType`.
* `pl.io.notifications.repository` - warstwa dostępu do danych oparta o czyste JPA (`EntityManager`, bez Spring Data).
* `pl.io.notifications.service` - logika biznesowa (`NotificationService`) oraz harmonogram przypomnień (`UpcomingEventScheduler`).
* `pl.io.notifications.controller` - warstwa REST dla Centrum Powiadomień (`NotificationCenterController`).

---

## Instrukcja konfiguracji Spring Boot

1. **Podpięcie modułu:** W klasie startowej `BackendApplication` wymagane jest zaimportowanie klasy konfiguracyjnej modułu:
    ```java
    @Import(NotificationsModuleConfig.class)
    ```
`NotificationsModuleConfig` automatycznie rejestruje `@ComponentScan("pl.io.notifications")`, `@EntityScan("pl.io.notifications.model")` oraz `@EnableScheduling`.

2. Baza danych: Encja `Notification` mapuje się na tabelę `notifications` (klucz główny `id` z `GenerationType.IDENTITY`). Transakcje są zarządzane przez `@Transactional` na poziomie `NotificationService`.

## Integracja z Modułem 2 (Wydarzenia)

1. Wysyłanie powiadomień o zmianie lub odwołaniu wydarzenia
Należy wstrzyknąć interface `pl.io.notifications.api.NotificationSender` i wywołać metodę 3-argumentową:

    ```java
    notificationSender.sendNotification(int eventId, String type, String message);
    ```

Obsługiwane wartości `type` (zgodne z `NotificationType`):
* DATE_TIME_CHANGED
* LOCATION_CHANGED
* DESCRIPTION_CHANGED
* EVENT_CANCELLED

2. Dostarczenie implementacji `EventProvider`
Moduł 2 powinien udostępnić bean implementujący `pl.io.notifications.api.EventProvider`:
* `Event getEvent(int eventId)` - zwraca szczegóły pojedynczego wydarzenia.
* `List<Event> getEvents()` - zwraca listę wydarzeń (wykorzystywane przez `UpcomingEventScheduler` do wysyłania `UPCOMING_EVENT_REMINDER` na 10 minut przed rozpoczęciem).

(Uwaga: Do czasu wpięcia docelowej implementacji z Modułu 2 działa tymczasowy `StubEventProvider` oznaczony jako `@ConditionalOnMissingBean(EventProvider.class)` - wyłączy się automatycznie po dodaniu właściwego beana).

## Integracja z Modułem 4 (Zapisy)
Moduł 4 wyłącznie wywołuje moduł powiadomień przy potwierdzeniu zapisu lub awansie z listy rezerwowej.

Należy wstrzyknąć interface `pl.io.notifications.api.NotificationSender` i wywołać metodę 4-argumentową:

    ```java
    notificationSender.sendNotification(int eventId, int userId, String type, String message);
    ```

Obsługiwane wartości `type` (zgodne z `NotificationType`):

* REGISTRATION_CONFIRMED - po zapisaniu uczestnika na wydarzenie.

* PROMOTED_FROM_WAITLIST - po przeniesieniu uczestnika z listy rezerwowej na listę główną.

### Obsługa błędów po stronie wywołującego
W przypadku podania nieprawidłowych danych wejściowych (np. `eventId <= 0`, `userId <= 0`, pusta treść, nieznany `type`) moduł rzuca `IllegalArgumentException`. W razie błędu komunikacji z bazą danych lub `EventProvider` rzucany jest `IllegalStateException`.

## Endpointy REST (Centrum Powiadomień)

* `GET /api/notifications` - pobiera listę wszystkich powiadomień posortowaną chronologicznie od najnowszych.

* `GET /api/notifications/{id}` - pobiera szczegóły powiadomienia i automatycznie oznacza je jako przeczytane (isRead = true).

* `PATCH /api/notifications/{id}/read` - oznacza wybrane powiadomienie jako przeczytane.