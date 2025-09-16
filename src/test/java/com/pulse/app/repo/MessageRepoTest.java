package com.pulse.app.repo;


import com.pulse.app.entity.Message;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
public
class MessageRepoTest {

    @Autowired
    MessageRepo repo;

    @Test
    void findByMatchIdOrderByTsAsc_ok() {
        Message a = new Message(); a.setMatchId(7L); a.setFromUserId(1L); a.setText("a"); a.setTs(Instant.now().minusSeconds(2)); repo.save(a);
        Message b = new Message(); b.setMatchId(7L); b.setFromUserId(2L); b.setText("b"); b.setTs(Instant.now().minusSeconds(1)); repo.save(b);
        Message c = new Message(); c.setMatchId(8L); c.setFromUserId(1L); c.setText("c"); c.setTs(Instant.now()); repo.save(c);

        List<Message> list = repo.findByMatchIdOrderByTsAsc(7L);
        assertEquals(2, list.size());
        assertEquals("a", list.get(0).getText());
        assertEquals("b", list.get(1).getText());
    }

    @Test
    void deleteByTsBefore_removesOld() {
        Instant cutoff = Instant.now().minusSeconds(60);

        Message old1 = new Message(); old1.setMatchId(1L); old1.setFromUserId(1L); old1.setText("old1"); old1.setTs(cutoff.minusSeconds(1)); repo.save(old1);
        Message keep = new Message(); keep.setMatchId(1L); keep.setFromUserId(1L); keep.setText("keep"); keep.setTs(cutoff.plusSeconds(1)); repo.save(keep);

        repo.deleteByTsBefore(cutoff);

        List<Message> left = repo.findByMatchIdOrderByTsAsc(1L);
        assertEquals(1, left.size());
        assertEquals("keep", left.get(0).getText());
    }
}