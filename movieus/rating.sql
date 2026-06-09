create table rating
(
    id          bigint auto_increment
        primary key,
    user_id     bigint                             not null,
    movie_id    bigint                             not null,
    score       decimal(2, 1)                      not null comment '1-5分',
    create_time datetime default CURRENT_TIMESTAMP null,
    constraint uk_user_movie
        unique (user_id, movie_id)
)
    charset = utf8mb4;

