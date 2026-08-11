package com.abraham.server.team.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.abraham.server.team.entity.Team;
import com.abraham.server.team.enums.TeamStatus;

public interface TeamRepository extends JpaRepository<Team, UUID> {
    @Query("SELECT t FROM Team t JOIN FETCH t.leader JOIN FETCH t.event " +
           "WHERE t.event.id = :eventId AND t.status = :status ORDER BY t.createdAt DESC")
    List<Team> findByEventIdAndStatusOrderByCreatedAtDesc(
        @Param("eventId") UUID eventId,
        @Param("status") TeamStatus status
    );

    @Query("SELECT t FROM Team t JOIN FETCH t.leader JOIN FETCH t.event WHERE t.status = :status ORDER BY t.createdAt DESC")
    List<Team> findByStatusOrderByCreatedAtDesc(TeamStatus status);

    boolean existsByEventId(UUID id);
}
