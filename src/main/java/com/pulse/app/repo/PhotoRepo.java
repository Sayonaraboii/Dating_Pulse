package com.pulse.app.repo;

import com.pulse.app.entity.Photo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PhotoRepo extends JpaRepository<Photo, Long> {
    List<Photo> findByUserId(Long userId);
}
