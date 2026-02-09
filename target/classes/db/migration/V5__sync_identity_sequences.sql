-- Seed migrations insert explicit IDs for reader and author.
-- Sync identity sequences so subsequent inserts use the next free value.
select setval(
    pg_get_serial_sequence('reader', 'id'),
    coalesce((select max(id) from reader), 1),
    true
);

select setval(
    pg_get_serial_sequence('author', 'id'),
    coalesce((select max(id) from author), 1),
    true
);
