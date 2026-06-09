create table movie_category
(
    id          bigint auto_increment
        primary key,
    movie_id    bigint not null,
    category_id bigint not null,
    constraint uk_movie_category
        unique (movie_id, category_id)
)
    charset = utf8mb4;

