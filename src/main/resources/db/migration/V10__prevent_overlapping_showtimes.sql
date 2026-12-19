CREATE EXTENSION IF NOT EXISTS btree_gist;

ALTER TABLE showtimes
ADD CONSTRAINT ex_showtimes_no_scheduled_overlap
EXCLUDE USING gist (
    auditorium_id WITH =,
    tstzrange(starts_at, ends_at, '[)') WITH &&
)
WHERE (status = 'SCHEDULED');