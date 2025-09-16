package com.pulse.app.repo;

import com.pulse.app.entity.MatchEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;


public interface MatchRepo extends JpaRepository<MatchEntity, Long> {
    List<MatchEntity> findByUserAOrUserB(Long a, Long b);
}
