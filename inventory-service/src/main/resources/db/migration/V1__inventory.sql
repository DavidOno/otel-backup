create table product (
    sku      text primary key,
    name     text           not null,
    category text           not null,
    price    numeric(10, 2) not null,
    stock    integer        not null,
    version  bigint         not null default 0
);

create table reservation (
    id         uuid primary key,
    order_id   uuid        not null,
    created_at timestamptz not null
);

create table reservation_line (
    reservation_id uuid    not null references reservation (id),
    sku            text    not null,
    quantity       integer not null
);

create index reservation_line_reservation_id_idx on reservation_line (reservation_id);

create table stock_movement (
    id         bigserial primary key,
    sku        text        not null,
    quantity   integer     not null,
    order_id   uuid,
    created_at timestamptz not null
);

insert into product (sku, name, category, price, stock) values
    ('KB-001', 'Mechanical Keyboard',         'peripherals', 89.90,  500000),
    ('MS-002', 'Wireless Mouse',              'peripherals', 39.90,  500000),
    ('MN-003', '27" Monitor',                 'displays',    279.00, 200000),
    ('HP-004', 'Noise Cancelling Headphones', 'audio',       199.00, 200000),
    ('CB-005', 'USB-C Cable',                 'accessories', 9.90,   900000),
    ('DS-006', 'Docking Station',             'accessories', 149.00, 200000),
    ('KC-007', 'Limited Edition Keycaps',     'limited',     59.00,  40);
