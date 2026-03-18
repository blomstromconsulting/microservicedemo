create table if not exists orders (
    id bigserial primary key,
    customer_name varchar(120) not null,
    product_name varchar(120) not null,
    quantity integer not null check (quantity > 0),
    created_at timestamptz not null default current_timestamp
);
