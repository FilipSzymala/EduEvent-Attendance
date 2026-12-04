package pl.io.backend.attendance.application;



public class AttendanceException extends RuntimeException {
    public enum Kind { INVALID_INPUT, UNAUTHENTICATED, FORBIDDEN, NOT_FOUND, CONFLICT, DEPENDENCY_UNAVAILABLE }

    private final Kind kind;
    private final String code;

    public AttendanceException(Kind kind, String code, String message) {
        super(message);
        this.kind = kind;
        this.code = code;
    }

    public Kind kind() { return kind; }
    public String code() { return code; }
}
