package com.movieus.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.movieus.entity.Comment;
import java.util.List;
import org.apache.ibatis.annotations.Select;

public interface CommentMapper extends BaseMapper<Comment> {
    @Select("""
        SELECT c.*, COALESCE(u.nickname, u.username, '匿名用户') AS username
        FROM comment c LEFT JOIN user u ON u.id = c.user_id
        WHERE c.movie_id = #{id} ORDER BY c.create_time DESC LIMIT 10
        """)
    List<Comment> latestForMovie(long id);
}
