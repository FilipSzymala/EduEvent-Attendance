package pl.io.backend.users.entities;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Version;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.LocalTime;

@MappedSuperclass
public abstract class AbstractEntity implements Serializable {
    @Version
    @Column(name = "VERSION")
    private long version = 0;

    @Column(name = "created_at")
    @NotNull
    public LocalDateTime createdAt = LocalDateTime.now();
}