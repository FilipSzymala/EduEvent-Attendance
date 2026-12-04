package pl.io.backend.users.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import pl.io.backend.users.entities.UserEnt;
import pl.io.backend.users.models.User;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<UserEnt, UUID> {
    Optional<UserEnt> findByUsername(String username);

    @Modifying
    @Transactional
    @Query("UPDATE UserEnt u SET u.active = :active WHERE u.id = :id")
    int updateActive(@Param("id") UUID id, @Param("active") boolean active);
}
