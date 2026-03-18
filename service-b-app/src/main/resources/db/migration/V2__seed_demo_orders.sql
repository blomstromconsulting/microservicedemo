insert into orders (customer_name, product_name, quantity, created_at)
values
    ('Alice', 'Keyboard', 2, current_timestamp - interval '2 day'),
    ('Bob', 'Monitor', 1, current_timestamp - interval '1 day')
on conflict do nothing;
