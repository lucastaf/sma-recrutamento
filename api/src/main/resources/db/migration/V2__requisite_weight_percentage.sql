DO $$
DECLARE
    constraint_name TEXT;
BEGIN
    FOR constraint_name IN
        SELECT conname
        FROM pg_constraint
        WHERE conrelid = 'openings_requirements'::regclass
          AND contype = 'c'
          AND pg_get_constraintdef(oid) ILIKE '%weight%'
    LOOP
        EXECUTE format('ALTER TABLE openings_requirements DROP CONSTRAINT %I', constraint_name);
    END LOOP;
END $$;

ALTER TABLE openings_requirements
    ALTER COLUMN weight TYPE INTEGER
    USING round(weight::NUMERIC * 100)::INTEGER;

ALTER TABLE openings_requirements
    ADD CONSTRAINT chk_openings_requirements_weight
    CHECK (weight >= 0 AND weight <= 100);
