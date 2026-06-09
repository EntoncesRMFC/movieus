package com.movieus.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.movieus.entity.Soundtrack;
import com.movieus.mapper.SoundtrackMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SoundtrackService extends ServiceImpl<SoundtrackMapper, Soundtrack> {

    /** 获取所有主题曲 */
    public List<Soundtrack> getAll() {
        return lambdaQuery().list();
    }

    /** 获取某部电影的主题曲 */
    public List<Soundtrack> getByMovie(Long movieId) {
        return lambdaQuery().eq(Soundtrack::getMovieId, movieId).list();
    }
}
