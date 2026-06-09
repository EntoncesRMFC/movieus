create table comment
(
    id          bigint auto_increment
        primary key,
    user_id     bigint                             not null,
    movie_id    bigint                             not null,
    content     text                               not null,
    create_time datetime default CURRENT_TIMESTAMP null
)
    charset = utf8mb4;

