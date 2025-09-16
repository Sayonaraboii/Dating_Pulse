package com.pulse.app.repo;

import com.pulse.app.entity.LikeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;


public interface LikeRepo extends JpaRepository<LikeEntity, Long> {
    boolean existsByFromUserIdAndToUserId(Long fromUserId, Long toUserId);
    Optional<LikeEntity> findByFromUserIdAndToUserId(Long fromUserId, Long toUserId);
}
