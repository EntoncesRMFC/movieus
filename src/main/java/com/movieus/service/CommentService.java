package com.movieus.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.movieus.entity.Comment;
import com.movieus.entity.User;
import com.movieus.mapper.CommentMapper;
import com.movieus.mapper.UserMapper;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CommentService extends ServiceImpl<CommentMapper, Comment> {

    private final UserMapper userMapper;

    public CommentService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    /** 分页获取电影的评论列表（含用户名） */
    public Page<Comment> getCommentsByMovie(Long movieId, int pageNum, int pageSize) {
        Page<Comment> page = new Page<>(pageNum, pageSize);
        Page<Comment> result = baseMapper.selectPage(page,
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Comment>()
                .eq(Comment::getMovieId, movieId)
                .orderByDesc(Comment::getCreateTime)
        );

        // 填充用户名
        if (!result.getRecords().isEmpty()) {
            var userIds = result.getRecords().stream()
                .map(Comment::getUserId).distinct().toList();
            Map<Long, String> userMap = userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(User::getId, u -> u.getNickname() != null ? u.getNickname() : u.getUsername()));
            result.getRecords().forEach(c -> c.setUsername(userMap.getOrDefault(c.getUserId(), "匿名用户")));
        }

        return result;
    }
}
