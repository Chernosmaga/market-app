drop table if exists items cascade;
drop table if exists files cascade;
drop table if exists orders cascade;
drop table if exists orders_items cascade;
drop table if exists order_items cascade;

create table files (
    id bigserial not null,
    file_url varchar,
    filename varchar,
    primary key (id)
);

create table items (
    id bigserial not null,
    title varchar,
    description varchar,
    price bigint,
    count int,
    file_id bigint null,
    primary key (id),
    constraint fk_item_files foreign key (file_id) references files(id) on delete cascade
);

create table orders (
    id bigserial not null,
    total bigint default 0,
    primary key (id)
);

create table orders_items (
    item_id bigint,
    order_id bigint,
    constraint fk_orders_items foreign key (item_id) references items(id) on delete cascade,
    constraint fk_items_orders foreign key (order_id) references orders(id) on delete cascade
);

create table order_items (
    id bigserial not null,
    item_id bigint,
    order_id bigint,
    price_at_purchase bigint,
    quantity int,
    total bigint default 0,
    purchased_at timestamp,
    primary key (id),
    constraint fk_order_items foreign key (item_id) references items(id) on delete cascade,
    constraint fk_order_orders foreign key (order_id) references orders(id) on delete cascade
);