CREATE FUNCTION `get_location`(p_location_id INT) RETURNS varchar(255) CHARSET utf8mb4
    READS SQL DATA
BEGIN
    DECLARE v_city VARCHAR(255);
    DECLARE v_state VARCHAR(255);
    DECLARE v_country VARCHAR(255);
    DECLARE v_location VARCHAR(255);
    DECLARE v_temp_loc VARCHAR(255);
    DECLARE v_type int;
    DECLARE v_parent_id int;

    -- fetch type of location from id
    select type into v_type from location_master where location_id = p_location_id;
    if v_type = 2 then
        SELECT parent_id INTO v_parent_id FROM location_master WHERE location_id = p_location_id;
        set v_location = CONCAT(p_location_id,',',v_parent_id);
        set p_location_id = v_parent_id;
        SELECT parent_id INTO v_parent_id FROM location_master WHERE location_id = p_location_id;
        set v_location = CONCAT(v_location,',',v_parent_id);
    elseif v_type = 1 then
        SELECT parent_id INTO v_parent_id FROM location_master WHERE location_id = p_location_id;
        set v_location = CONCAT(p_location_id,',',v_parent_id);
    else
        set v_location = p_location_id;
    end if;

    -- Return the results
RETURN v_location;
END