package com.pulse.app.repo;

import com.pulse.app.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
public
class UserRepoTest {

    @Autowired
    UserRepo repo;

    @Test
    void findByPhoneOrEmail_ok() {
        User u = new User();
        u.setPhoneOrEmail("a@b.c");
        repo.save(u);

        Optional<User> byEmail = repo.findByPhoneOrEmail("a@b.c");
        assertTrue(byEmail.isPresent());
        assertEquals("a@b.c", byEmail.get().getPhoneOrEmail());
        assertNotNull(byEmail.get().getId());
    }
}