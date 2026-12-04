create table customer_order (
    id              uuid primary key,
    customer_id     text        not null,
    status          text        not null,
    tracking_number text,
    created_at      timestamptz not null
);

create index customer_order_created_at_idx on customer_order (created_at desc);
create index customer_order_status_created_at_idx on customer_order (status, created_at desc);

create table order_line (
    order_id uuid    not null references customer_order (id),
    sku      text    not null,
    quantity integer not null
);

create index order_line_order_id_idx on order_line (order_id);
