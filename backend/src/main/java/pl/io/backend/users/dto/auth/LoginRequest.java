package pl.io.backend.users.dto.auth;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

public class LoginRequest {
    @JsonProperty("username")
    @NotBlank
    public String username;

    @JsonProperty("password")
    @NotBlank
    public String password;
}
