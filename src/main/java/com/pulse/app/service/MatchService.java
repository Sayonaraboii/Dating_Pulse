package com.pulse.app.service;


import com.pulse.app.entity.LikeEntity;
import com.pulse.app.entity.MatchEntity;
import com.pulse.app.repo.LikeRepo;
import com.pulse.app.repo.MatchRepo;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class MatchService {
    private final LikeRepo likes;
    private final MatchRepo matches;


    public MatchService(LikeRepo likes, MatchRepo matches) {
        this.likes = likes; this.matches = matches;
    }


    public MatchEntity like(long fromUserId, long toUserId) {
        if (!likes.existsByFromUserIdAndToUserId(fromUserId, toUserId)) {
            LikeEntity l = new LikeEntity();
            l.setFromUserId(fromUserId);
            l.setToUserId(toUserId);
            likes.save(l);
        }
// проверяем взаимность
        var back = likes.findByFromUserIdAndToUserId(toUserId, fromUserId);
        if (back.isPresent()) {
            MatchEntity m = new MatchEntity();
            m.setUserA(fromUserId);
            m.setUserB(toUserId);
            return matches.save(m);
        }
        return null; // пока нет матча
    }


    public List<MatchEntity> myMatches(long userId) {
        return matches.findByUserAOrUserB(userId, userId);
    }
}
