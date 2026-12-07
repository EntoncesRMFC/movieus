package com.movieus.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.movieus.entity.Rating;
import java.util.List;
import org.apache.ibatis.annotations.*;

public interface RatingMapper extends BaseMapper<Rating> {
    @Select("SELECT score FROM rating WHERE user_id=#{user} AND movie_id=#{movie}")
    Double score(long user, long movie);

    @Select("SELECT movie_id FROM rating WHERE user_id=#{user} AND score >= 4")
    List<Long> liked(long user);

    @Insert("""
        INSERT INTO rating(user_id, movie_id, score) VALUES(#{user}, #{movie}, #{score})
        ON DUPLICATE KEY UPDATE score=#{score}, create_time=CURRENT_TIMESTAMP
        """)
    void rate(long user, long movie, double score);

    @Update("UPDATE movie SET avg_rating=(SELECT ROUND(AVG(score),1) FROM rating WHERE movie_id=#{movie}) WHERE id=#{movie}")
    void refreshAverage(long movie);
}
