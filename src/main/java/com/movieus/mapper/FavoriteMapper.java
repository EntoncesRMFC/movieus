package com.movieus.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.movieus.entity.Favorite;
import com.movieus.entity.Movie;
import java.util.List;
import org.apache.ibatis.annotations.*;

public interface FavoriteMapper extends BaseMapper<Favorite> {
    @Select("SELECT movie_id FROM favorite WHERE user_id = #{user}")
    List<Long> movieIds(long user);

    @Select("SELECT m.* FROM movie m JOIN favorite f ON f.movie_id=m.id WHERE f.user_id=#{user} AND m.status=1 ORDER BY m.id")
    List<Movie> movies(long user);

    @Select("SELECT EXISTS(SELECT 1 FROM favorite WHERE user_id=#{user} AND movie_id=#{movie})")
    boolean contains(long user, long movie);

    @Delete("DELETE FROM favorite WHERE user_id=#{user} AND movie_id=#{movie}")
    int remove(long user, long movie);

    @Insert("INSERT INTO favorite(user_id,movie_id) VALUES(#{user},#{movie})")
    void add(long user, long movie);
}
