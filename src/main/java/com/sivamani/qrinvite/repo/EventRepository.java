package com.sivamani.qrinvite.repo;

import com.sivamani.qrinvite.domain.Event;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventRepository extends JpaRepository<Event, Long> {
}
