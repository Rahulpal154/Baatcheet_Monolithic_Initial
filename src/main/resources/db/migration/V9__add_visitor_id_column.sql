DELIMITER $$
CREATE PROCEDURE add_column_if_not_exists()
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM INFORMATION_SCHEMA.COLUMNS
        WHERE TABLE_NAME = 'user_submission'
        AND COLUMN_NAME = 'visitor_id'
    ) THEN
        ALTER TABLE user_submission
        ADD COLUMN visitor_id INT DEFAULT NULL;
    END IF;

    IF NOT EXISTS (
        SELECT 1
        FROM INFORMATION_SCHEMA.COLUMNS
        WHERE TABLE_NAME = 'authors'
        AND COLUMN_NAME = 'visitor_id'
    ) THEN
        ALTER TABLE authors
        ADD COLUMN visitor_id INT DEFAULT NULL;
    END IF;
END$$
DELIMITER ;

CALL add_column_if_not_exists();