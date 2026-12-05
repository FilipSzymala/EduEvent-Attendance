package pl.io.backend.attendance.adapter.persistence.mapper;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import pl.io.backend.attendance.domain.AttendanceMethod;

@Converter
public class AttendanceMethodSetConverter implements AttributeConverter<Set<AttendanceMethod>, String> {
    @Override public String convertToDatabaseColumn(Set<AttendanceMethod> methods) {
        return methods.stream().sorted().map(Enum::name).collect(Collectors.joining(","));
    }
    @Override public Set<AttendanceMethod> convertToEntityAttribute(String value) {
        return Arrays.stream(value.split(",")).map(AttendanceMethod::valueOf).collect(Collectors.toSet());
    }
}
