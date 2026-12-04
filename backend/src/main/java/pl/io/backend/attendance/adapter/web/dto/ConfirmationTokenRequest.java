package pl.io.backend.attendance.adapter.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ConfirmationTokenRequest(@NotBlank @Size(max = 100) String token) {}
