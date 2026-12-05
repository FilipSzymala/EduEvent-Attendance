package pl.io.backend.users;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.web.client.RestClient;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class UsersTest {
    private final RestTestClient client = RestTestClient.bindToServer()
            .baseUrl("http://localhost:8080").build();
    private final RestClient rest = RestClient.builder()
            .baseUrl("http://localhost:8080").build();

    private Map<String, Object> userCreatePayload(String username, String type, String firstName, String lastName, String email, String password) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("username", username);
        payload.put("type", type);
        payload.put("first_name", firstName);
        payload.put("last_name", lastName);
        payload.put("email", email);
        payload.put("password", password);
        return payload;
    }

    private Map<String, Object> signupPayload(
            String username, String firstName,
            String lastName, String email, String password) {

        Map<String, Object> payload = new HashMap<>();

        payload.put("username", username);
        payload.put("first_name", firstName);
        payload.put("last_name", lastName);
        payload.put("email", email);
        payload.put("password", password);

        return payload;
    }

    private Map<String, Object> loginPayload(
            String username, String password) {

        Map<String, Object> payload = new HashMap<>();

        payload.put("username", username);
        payload.put("password", password);

        return payload;
    }

    @Test
    public void createUserTest() {

        Random r= new Random();
        String username = "username-" + r.nextInt(1000000000);
/*
        client.post().uri("/users/")
                .contentType(MediaType.APPLICATION_JSON)
                .body(userCreatePayload(username, "admin", "first", "last", "email@example.com", "password"))
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.id").isNotEmpty()
                .jsonPath("$.username").isEqualTo("username")
                .jsonPath("$.email").isEqualTo("email@example.com")
                .jsonPath("$.type").isEqualTo("admin");*/
    }

    @Test
    public void signupWithoutPasswordTest() {

        Map<String, Object> payload = signupPayload(
                "username", "Jan", "Kowalski",
                "email@example.com", "password");

        payload.remove("password");

        client.post().uri("/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .body(payload)
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    public void signupTest() {

        Random r = new Random();
        String username = "username-" + r.nextInt(1000000000);
        String email = username + "@example.com";

        client.post().uri("/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .body(signupPayload(username, "Jan", "Kowalski",
                        email, "password"))
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.id").isNotEmpty()
                .jsonPath("$.username").isEqualTo(username)
                .jsonPath("$.first_name").isEqualTo("Jan")
                .jsonPath("$.last_name").isEqualTo("Kowalski")
                .jsonPath("$.email").isEqualTo(email)
                .jsonPath("$.type").isEqualTo("participant")
                .jsonPath("$.password").doesNotExist()
                .jsonPath("$.password_hash").doesNotExist();
    }

    @Test
    public void signupWithEmptyUsernameTest() {

        client.post().uri("/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .body(signupPayload("", "Jan", "Kowalski",
                        "email@example.com", "password"))
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    public void loginTest() {

        Random r = new Random();
        String username = "username-" + r.nextInt(1000000000);

        client.post().uri("/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .body(signupPayload(username, "Jan", "Kowalski",
                        username + "@example.com", "password"))
                .exchange()
                .expectStatus().isCreated();

        client.post().uri("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .body(loginPayload(username, "password"))
                .exchange()
                .expectStatus().isOk()
                .expectHeader().exists("Set-Cookie");
    }

    @Test
    public void loginWithWrongPasswordTest() {
        Random r = new Random();
        String username = "username-" + r.nextInt(1000000000);

        client.post().uri("/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .body(signupPayload(username, "Jan", "Kowalski",
                        username + "@example.com", "password"))
                .exchange()
                .expectStatus().isCreated();

        client.post().uri("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .body(loginPayload(username, "wrong-password"))
                .exchange()
                .expectStatus().isUnauthorized();
    }
}
