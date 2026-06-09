create table favorite
(
    id          bigint auto_increment
        primary key,
    user_id     bigint                             not null,
    movie_id    bigint                             not null,
    create_time datetime default CURRENT_TIMESTAMP null,
    constraint uk_user_movie
        unique (user_id, movie_id)
)
    charset = utf8mb4;

