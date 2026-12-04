package pl.io.backend.attendance.adapter.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import pl.io.backend.attendance.domain.AttendanceMethod;

@Entity
@Table(name = "confirmation_access")
public class ConfirmationAccessEntity {
    @Id
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "day_id", nullable = false)
    private AttendanceDayEntity day;
    @Enumerated(EnumType.STRING)
    @Column(name = "method", nullable = false, length = 16)
    private AttendanceMethod method;
    @Column(name = "token_hash", nullable = false, unique = true, length = 64)
    private String tokenHash;
    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;
    @Column(name = "revoked", nullable = false)
    private boolean revoked;
    public UUID getId() { return id; }
    public AttendanceDayEntity getDay() { return day; }
    public AttendanceMethod getMethod() { return method; }
    public String getTokenHash() { return tokenHash; }
    public Instant getExpiresAt() { return expiresAt; }
    public boolean isRevoked() { return revoked; }
    public void setId(UUID id) { this.id = id; }
    public void setDay(AttendanceDayEntity day) { this.day = day; }
    public void setMethod(AttendanceMethod method) { this.method = method; }
    public void setTokenHash(String tokenHash) { this.tokenHash = tokenHash; }
    public void setExpiresAt(Instant expiresAt) { this.expiresAt = expiresAt; }
    public void setRevoked(boolean revoked) { this.revoked = revoked; }
    public ConfirmationAccessEntity() {}
}
