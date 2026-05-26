CREATE OR REPLACE VIEW `story_views` AS
SELECT
    sd.story_id,
    sm.title,
    sm.story_desc,
    sm.speech_bubble_color,
    sm.story_background_card_uri,
    stm.tag_id,
    tm.tag_desc,
    stm2.trigger_id,
    trm.trigger_desc,
    auth.author_id,
    auth.author_name,
    auth.author_age,
    auth.author_avatar,
    auth.author_gender_id,
    auth.author_gender_name,
    auth.author_city_id,
    auth.author_city_name,
    auth.author_state_id,
    auth.author_country_id,
    GROUP_CONCAT(DISTINCT acm.community_id) AS community_ids,
    stmp.story_type,
    sm.read_time,
    sm.is_saved,
    sm.updated_on,
    urm.reaction_type
from
    section_master ssm
LEFT JOIN
    story_details sd USING(story_details_id)
LEFT JOIN
    story_master sm ON sm.id = sd.story_id
JOIN
    story_tag_map stm ON stm.story_id = sm.id
JOIN
    (SELECT id , tag_desc FROM tag_master) tm ON stm.tag_id = tm.id
JOIN
    authors auth ON auth.author_id = sm.author_id
JOIN
	author_community_map acm on acm.author_id = auth.author_id
JOIN
    story_trigger_map stm2 ON stm2.story_id = sm.id
JOIN
	(select id, trigger_desc from trigger_master)trm on stm2.trigger_id = trm.id
Join
	story_type_map stmp on stmp.story_id = sm.id
JOIN
    user_reaction_map urm using(section_id)
GROUP BY
    sd.story_id,
    sm.title,
    sm.story_desc,
    sm.speech_bubble_color,
    sm.story_background_card_uri,
    stm.tag_id,
    tm.tag_desc,
    auth.author_id,
    auth.author_name,
    auth.author_age,
    auth.author_avatar,
    auth.author_gender_id,
    auth.author_gender_name,
    auth.author_city_id,
    auth.author_city_name,
	auth.author_state_id,
    auth.author_country_id,
    stm2.trigger_id,
    trm.trigger_desc,
    stmp.story_type,
    sm.read_time,
    sm.is_saved,
    sm.updated_on,
    urm.reaction_type;