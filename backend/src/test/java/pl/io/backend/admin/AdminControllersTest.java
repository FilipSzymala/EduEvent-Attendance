package pl.io.backend.admin;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.client.ExchangeResult;
import org.springframework.test.web.servlet.client.RestTestClient;
import pl.io.backend.admin.dto.OrganizerActivity;
import pl.io.backend.admin.dto.UserActivity;
import pl.io.backend.event.api.CurrentUser;
import pl.io.backend.event.domain.enums.EventStatus;
import pl.io.backend.event.integration.provided.EventInfo;
import pl.io.backend.event.repository.EventRepository;
import pl.io.backend.users.api.UserInfo;
import pl.io.backend.users.dto.users.CreateUserRequest;
import pl.io.backend.users.models.User;
import pl.io.backend.users.repositories.UserRepository;
import pl.io.backend.users.services.UserService;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("dev")
class AdminControllersTest {

    private static final String PASSWORD = "StrongPassword123!";

    @LocalServerPort
    private int port;

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EventRepository eventRepository;

    private RestTestClient client;
    private final List<UUID> createdUserIds = new ArrayList<>();
    private final List<UUID> createdEventIds = new ArrayList<>();

    private String adminCookie;

    @BeforeEach
    void setUp() {
        client = RestTestClient.bindToServer(new JdkClientHttpRequestFactory())
                .baseUrl("http://localhost:" + port)
                .build();

        User admin = createUserInDb("admin", "admin");
        adminCookie = loginAndGetCookie(admin.getUsername(), PASSWORD);
    }

    @AfterEach
    void tearDown() {
        if (!createdEventIds.isEmpty()) {
            eventRepository.deleteAllById(createdEventIds);
            createdEventIds.clear();
        }
        if (!createdUserIds.isEmpty()) {
            userRepository.deleteAllById(createdUserIds);
            createdUserIds.clear();
        }
    }

    private User createUserInDb(String prefix, String type) {
        String unique = prefix + "-" + UUID.randomUUID().toString().substring(0, 8);
        CreateUserRequest request = new CreateUserRequest();
        request.username = unique;
        request.type = type;
        request.firstName = "Test";
        request.lastName = type;
        request.email = unique + "@example.com";
        request.password = PASSWORD;

        User saved = userService.save(request);
        createdUserIds.add(saved.getId());
        return saved;
    }

    private String loginAndGetCookie(String username, String password) {
        ExchangeResult result = client.post().uri("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("username", username, "password", password))
                .exchange()
                .expectStatus().isOk()
                .expectHeader().exists(HttpHeaders.SET_COOKIE)
                .returnResult();

        String setCookie = result.getResponseHeaders().getFirst(HttpHeaders.SET_COOKIE);
        assertThat(setCookie).isNotBlank();
        return setCookie.split(";", 2)[0];
    }

    private Map<String, Object> eventPayload(String name) {
        Instant start = Instant.now().plus(Duration.ofDays(3)).truncatedTo(ChronoUnit.SECONDS);
        Instant end = start.plus(Duration.ofHours(2));
        Map<String, Object> payload = new HashMap<>();
        payload.put("name", name);
        payload.put("description", "Opis wydarzenia testowego");
        payload.put("agenda", "Agenda testowa");
        payload.put("limit", 40);
        payload.put("startDate", start.toString());
        payload.put("endDate", end.toString());
        return payload;
    }

    private EventInfo createEventViaRest(UUID ownerId, String name, boolean draft) {
        String uri = draft ? "/api/events/drafts" : "/api/events";
        EventInfo created = client.post().uri(uri)
                .header(CurrentUser.HEADER, ownerId.toString())
                .contentType(MediaType.APPLICATION_JSON)
                .body(eventPayload(name))
                .exchange()
                .expectStatus().isCreated()
                .expectBody(EventInfo.class)
                .returnResult()
                .getResponseBody();

        assertThat(created).isNotNull();
        createdEventIds.add(created.id());
        return created;
    }

    // --- Autoryzacja /admin/** ---

    @Test
    void unauthenticatedRequestsToAdminEndpointsReturn401() {
        client.get().uri("/admin/users")
                .exchange()
                .expectStatus().isUnauthorized();

        client.get().uri("/admin/event")
                .exchange()
                .expectStatus().isUnauthorized();

        client.get().uri("/admin/activity/organizers")
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void participantRequestsToAdminEndpointsReturn403() {
        User participant = createUserInDb("participant", "participant");
        String participantCookie = loginAndGetCookie(participant.getUsername(), PASSWORD);

        client.get().uri("/admin/users")
                .header(HttpHeaders.COOKIE, participantCookie)
                .exchange()
                .expectStatus().isForbidden();

        client.get().uri("/admin/event")
                .header(HttpHeaders.COOKIE, participantCookie)
                .exchange()
                .expectStatus().isForbidden();

        client.get().uri("/admin/activity/organizers")
                .header(HttpHeaders.COOKIE, participantCookie)
                .exchange()
                .expectStatus().isForbidden();
    }

    // --- AdminUserController ---

    @Test
    void adminGetsAllUsersAndSingleUserById() {
        User participant = createUserInDb("part", "participant");

        List<UserInfo> users = client.get().uri("/admin/users")
                .header(HttpHeaders.COOKIE, adminCookie)
                .exchange()
                .expectStatus().isOk()
                .expectBody(new ParameterizedTypeReference<List<UserInfo>>() {})
                .returnResult()
                .getResponseBody();

        assertThat(users).isNotNull();
        assertThat(users).extracting(UserInfo::id).contains(participant.getId());

        client.get().uri("/admin/users/" + participant.getId())
                .header(HttpHeaders.COOKIE, adminCookie)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.id").isEqualTo(participant.getId().toString())
                .jsonPath("$.username").isEqualTo(participant.getUsername())
                .jsonPath("$.role").isEqualTo("participant");
    }

    @Test
    void adminGets404ForUnknownUser() {
        client.get().uri("/admin/users/" + UUID.randomUUID())
                .header(HttpHeaders.COOKIE, adminCookie)
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void adminDeactivatesAndReactivatesUser() {
        User participant = createUserInDb("toggle", "participant");

        client.patch().uri("/admin/users/" + participant.getId() + "/deactivate")
                .header(HttpHeaders.COOKIE, adminCookie)
                .exchange()
                .expectStatus().isOk();

        assertThat(userRepository.findById(participant.getId()).orElseThrow().getActive()).isFalse();

        // Dezaktywowany użytkownik nie może się zalogować
        client.post().uri("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("username", participant.getUsername(), "password", PASSWORD))
                .exchange()
                .expectStatus().isUnauthorized();

        client.patch().uri("/admin/users/" + participant.getId() + "/activate")
                .header(HttpHeaders.COOKIE, adminCookie)
                .exchange()
                .expectStatus().isOk();

        assertThat(userRepository.findById(participant.getId()).orElseThrow().getActive()).isTrue();

        // Po ponownej aktywacji logowanie działa
        client.post().uri("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("username", participant.getUsername(), "password", PASSWORD))
                .exchange()
                .expectStatus().isOk();
    }

    // --- AdminEventController ---

    @Test
    void adminGetsAllEventsAndEventById() {
        User organizer = createUserInDb("org", "organizer");
        EventInfo created = createEventViaRest(organizer.getId(), "Konferencja EduEvent", false);

        List<EventInfo> events = client.get().uri("/admin/event")
                .header(HttpHeaders.COOKIE, adminCookie)
                .exchange()
                .expectStatus().isOk()
                .expectBody(new ParameterizedTypeReference<List<EventInfo>>() {})
                .returnResult()
                .getResponseBody();

        assertThat(events).isNotNull();
        assertThat(events).extracting(EventInfo::id).contains(created.id());

        client.get().uri("/admin/event/" + created.id())
                .header(HttpHeaders.COOKIE, adminCookie)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.id").isEqualTo(created.id().toString())
                .jsonPath("$.name").isEqualTo("Konferencja EduEvent")
                .jsonPath("$.ownerId").isEqualTo(organizer.getId().toString())
                .jsonPath("$.status").isEqualTo("PUBLISHED");
    }

    @Test
    void adminGets404ForUnknownEvent() {
        client.get().uri("/admin/event/" + UUID.randomUUID())
                .header(HttpHeaders.COOKIE, adminCookie)
                .exchange()
                .expectStatus().isNotFound();
    }

    // --- AdminActivityController ---

    @Test
    void adminGetsOrganizersActivityIncludingDrafts() {
        User organizer = createUserInDb("org-act", "organizer");
        createEventViaRest(organizer.getId(), "Opublikowane wydarzenie", false);
        createEventViaRest(organizer.getId(), "Szkic wydarzenia", true);

        List<OrganizerActivity> activities = client.get().uri("/admin/activity/organizers")
                .header(HttpHeaders.COOKIE, adminCookie)
                .exchange()
                .expectStatus().isOk()
                .expectBody(new ParameterizedTypeReference<List<OrganizerActivity>>() {})
                .returnResult()
                .getResponseBody();

        assertThat(activities).isNotNull();
        OrganizerActivity organizerActivity = activities.stream()
                .filter(a -> a.organizerId().equals(organizer.getId()))
                .findFirst()
                .orElseThrow();

        assertThat(organizerActivity.totalEvents()).isEqualTo(2);
        assertThat(organizerActivity.activeEvents()).isEqualTo(1);
        assertThat(organizerActivity.endedEvents()).isEqualTo(0);
        assertThat(organizerActivity.cancelledEvents()).isEqualTo(0);
        assertThat(organizerActivity.eventsByStatus().get(EventStatus.PUBLISHED)).isEqualTo(1L);
        assertThat(organizerActivity.eventsByStatus().get(EventStatus.DRAFT)).isEqualTo(1L);
    }

    @Test
    void adminGetsUserActivityAnd404ForUnknownUser() {
        User participant = createUserInDb("user-act", "participant");

        UserActivity activity = client.get().uri("/admin/activity/user/" + participant.getId())
                .header(HttpHeaders.COOKIE, adminCookie)
                .exchange()
                .expectStatus().isOk()
                .expectBody(UserActivity.class)
                .returnResult()
                .getResponseBody();

        assertThat(activity).isNotNull();
        assertThat(activity.userId()).isEqualTo(participant.getId());
        assertThat(activity.totalEvents()).isEqualTo(0);
        assertThat(activity.totalAttendanceDays()).isEqualTo(0);
        assertThat(activity.attendanceRate()).isNull();

        client.get().uri("/admin/activity/user/" + UUID.randomUUID())
                .header(HttpHeaders.COOKIE, adminCookie)
                .exchange()
                .expectStatus().isNotFound();
    }
}
