-- Replace the old patient-bound files table with a general file_metadata store,
-- link patients via patient_file_id, and reshape suggestions around uploaded files.

-- Step 1: Create file_metadata table
CREATE TABLE IF NOT EXISTS file_metadata
(
    id            BIGSERIAL PRIMARY KEY,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    original_name VARCHAR(100),
    stored_name   VARCHAR(100),
    mime_type     VARCHAR(50),
    size          BIGINT       NOT NULL
);

-- Step 2: Drop the obsolete files table (and its FK)
ALTER TABLE IF EXISTS files
    DROP CONSTRAINT IF EXISTS fk_files_patient;

DELETE FROM suggestions;
DELETE FROM files;
DROP TABLE IF EXISTS files;

-- Step 3: Add patient_file_id to patients (nullable; unique when set)
ALTER TABLE patients
    ADD COLUMN IF NOT EXISTS patient_file_id BIGINT;

DO
$$
    BEGIN
        IF NOT EXISTS (SELECT 1
                       FROM pg_constraint
                       WHERE conname = 'uq_patients_patient_file_id') THEN
            ALTER TABLE patients
                ADD CONSTRAINT uq_patients_patient_file_id UNIQUE (patient_file_id);
        END IF;
    END
$$;

ALTER TABLE suggestions
    DROP CONSTRAINT IF EXISTS fk_suggestions_category;

ALTER TABLE suggestions
    DROP COLUMN IF EXISTS suggestion_category_id;

ALTER TABLE suggestions


ALTER TABLE suggestions
    DROP COLUMN IF EXISTS cost;

ALTER TABLE suggestions
    DROP COLUMN IF EXISTS status;

ALTER TABLE suggestions
    ADD COLUMN IF NOT EXISTS suggestion_file_id BIGINT;

DO
$$
    BEGIN
        IF EXISTS (SELECT 1
                   FROM information_schema.columns
                   WHERE table_name = 'suggestions'
                     AND column_name = 'suggestion_file_id'
                     AND is_nullable = 'YES') THEN
            ALTER TABLE suggestions
                ALTER COLUMN suggestion_file_id SET NOT NULL;
        END IF;
    END
$$;

DO
$$
    BEGIN
        IF NOT EXISTS (SELECT 1
                       FROM pg_constraint
                       WHERE conname = 'uq_suggestions_suggestion_file_id') THEN
            ALTER TABLE suggestions
                ADD CONSTRAINT uq_suggestions_suggestion_file_id UNIQUE (suggestion_file_id);
        END IF;
    END
$$;
