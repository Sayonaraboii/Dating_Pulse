package com.pulse.app.repo;

import com.pulse.app.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;


public interface MessageRepo extends JpaRepository<Message, Long> {
    List<Message> findByMatchIdOrderByTsAsc(Long matchId);
    void deleteByTsBefore(Instant ts);
}
