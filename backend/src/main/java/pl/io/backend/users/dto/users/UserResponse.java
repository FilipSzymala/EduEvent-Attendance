package pl.io.backend.users.dto.users;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

public class UserResponse {

    @JsonProperty("id")
    @NotBlank
    public UUID id;

    @JsonProperty("type")
    @NotBlank
    public String type;

    @JsonProperty("username")
    @NotBlank
    public String username;

    @JsonProperty("first_name")
    @NotBlank
    public String firstName;

    @JsonProperty("last_name")
    @NotBlank
    public String lastName;

    @JsonProperty("email")
    @NotBlank
    @Email
    public String email;

    public UserResponse(UUID id, String type, String username, String firstName, String lastName, String email) {
        this.id = id;
        this.type = type;
        this.username = username;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
    }
}


