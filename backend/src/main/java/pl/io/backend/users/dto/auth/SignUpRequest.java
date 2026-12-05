package pl.io.backend.users.dto.auth;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class SignUpRequest {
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

    @JsonProperty("password")
    @NotBlank
    public String password;
}