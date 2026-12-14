package com.eventlab.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.eventlab.entity.Event;

public interface EventRepository extends JpaRepository<Event, Long> {

}
