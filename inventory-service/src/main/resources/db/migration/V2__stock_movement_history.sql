-- Two years of historical stock movements (incoming deliveries and past sales).
insert into stock_movement (sku, quantity, created_at)
select (array ['KB-001', 'MS-002', 'MN-003', 'HP-004', 'CB-005', 'DS-006'])[1 + (n % 6)],
       case when n % 10 = 0 then 50 else -1 - (n % 3) end,
       now() - interval '2 years' + (n * interval '12 seconds')
from generate_series(1, 5000000) as n;
