package com.movieus.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.movieus.entity.Soundtrack;
import java.util.List;
import org.apache.ibatis.annotations.Select;

public interface SoundtrackMapper extends BaseMapper<Soundtrack> {
    @Select("SELECT * FROM soundtrack WHERE movie_id=#{id}")
    List<Soundtrack> forMovie(long id);
}
