create table shipment (
    id              uuid primary key,
    order_id        uuid        not null,
    status          text        not null,
    carrier         text        not null,
    tracking_number text,
    created_at      timestamptz not null,
    dispatched_at   timestamptz
);

create index shipment_order_id_idx on shipment (order_id);
create index shipment_status_created_at_idx on shipment (status, created_at desc);

-- db-scheduler task table (https://github.com/kagkarlsson/db-scheduler, postgresql_tables.sql)
create table scheduled_tasks (
    task_name            text                     not null,
    task_instance        text                     not null,
    task_data            bytea,
    execution_time       timestamp with time zone not null,
    picked               boolean                  not null,
    picked_by            text,
    last_success         timestamp with time zone,
    last_failure         timestamp with time zone,
    consecutive_failures int,
    last_heartbeat       timestamp with time zone,
    version              bigint                   not null,
    priority             smallint,
    primary key (task_name, task_instance)
);

create index execution_time_idx on scheduled_tasks (execution_time);
create index last_heartbeat_idx on scheduled_tasks (last_heartbeat);
create index priority_execution_time_idx on scheduled_tasks (priority desc, execution_time asc);
