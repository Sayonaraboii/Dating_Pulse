package com.pulse.app.repo;

import com.pulse.app.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;


public interface UserRepo extends JpaRepository<User, Long> {
    Optional<User> findByPhoneOrEmail(String phoneOrEmail);
}
