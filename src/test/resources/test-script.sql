drop table if exists items cascade;
drop table if exists files cascade;

create table items (
    id bigserial not null,
    title varchar,
    description varchar,
    price bigint,
    count int,
    primary key (id)
);

create table files (
    id bigserial not null,
    file_url varchar,
    filename varchar,
    item_id bigserial,
    constraint item_id foreign key (item_id) references items(id) on delete cascade
);