package com.movieus.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.movieus.entity.UserBehavior;
import com.movieus.mapper.UserBehaviorMapper;
import org.springframework.stereotype.Service;

@Service
public class UserBehaviorService extends ServiceImpl<UserBehaviorMapper, UserBehavior> {

    /** 记录用户行为 */
    public void record(Long userId, Long movieId, String behavior, Integer duration) {
        UserBehavior ub = new UserBehavior();
        ub.setUserId(userId);
        ub.setMovieId(movieId);
        ub.setBehavior(behavior);
        ub.setDuration(duration != null ? duration : 0);
        save(ub);
    }
}
