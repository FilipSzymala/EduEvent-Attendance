package pl.io.backend.attendance.api.dto;

import java.util.List;

public record PageDto<T>(List<T> content, int page, int size, long totalElements) {}
