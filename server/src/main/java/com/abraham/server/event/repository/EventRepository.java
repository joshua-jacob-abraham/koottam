package com.abraham.server.event.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.abraham.server.event.entity.Event;

public interface EventRepository extends JpaRepository<Event, UUID> {
    
}
