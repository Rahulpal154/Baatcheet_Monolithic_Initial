CREATE OR REPLACE VIEW `story_list_view` AS
select distinct
    sm.id,
    sm.title,
    sm.story_desc,
    sm.speech_bubble_color,
    sm.story_background_card_uri,
    stm.tag_id,
	stmp.trigger_id,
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
    stmp2.story_type,
    sm.read_time,
    sm.is_saved,
    sm.updated_on,
    group_concat(distinct temp_section.reaction_type) as reaction_type,
    sm.story_status
from
    story_master sm
inner join
    authors auth using(author_id)
left JOIN
	author_community_map acm on acm.author_id = auth.author_id
left join
    story_tag_map stm on stm.story_id = sm.id
left join
    story_trigger_map stmp on stmp.story_id = sm.id
left join
    (select sec.section_id, sd.story_id, group_concat(reaction_type) as reaction_type from section_master sec
left join
    user_reaction_map using(section_id)
inner join
    story_details sd using (story_details_id)
group by
    sec.section_id) temp_section on temp_section.story_id = sm.id
left join
    story_type_map stmp2 on stmp2.story_id = sm.id
where story_status = 2
group by
    sm.id,
    auth.author_id,
    stm.tag_id,
    stmp.trigger_id,
    stmp2.story_type;