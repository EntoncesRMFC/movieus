package com.movieus.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.movieus.entity.Movie;
import java.util.List;
import org.apache.ibatis.annotations.*;

public interface MovieMapper extends BaseMapper<Movie> {
    @Update("UPDATE movie SET view_count=view_count+1 WHERE id=#{id} AND status<>0")
    void countView(long id);

    @Select("""
        SELECT m.* FROM movie m JOIN movie_category c ON c.movie_id=m.id
        WHERE c.category_id=#{id} AND m.status=1 ORDER BY m.create_time DESC
        """)
    List<Movie> byCategory(long id);

    @Select("SELECT category_id FROM movie_category WHERE movie_id=#{id}")
    List<Long> categories(long id);

    @Delete("DELETE FROM movie_category WHERE movie_id=#{id}")
    void clearCategories(long id);

    @Insert("INSERT INTO movie_category(movie_id, category_id) VALUES(#{movie},#{category})")
    void addCategory(long movie, long category);
}
