package in.lattice.baatcheet.story.repository;

import in.lattice.baatcheet.story.entity.StoryTag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StoryTagRepository extends JpaRepository<StoryTag,Integer> {
    @Query(value = "SELECT COUNT(sm.id) - (SELECT COUNT(trigger_id) FROM user_trigger_map WHERE user_id = ?) as story_count,\n" +
            "    tm.id, tm.tag_desc FROM story_master sm JOIN story_tag_map stm ON stm.story_id = sm.id JOIN\n" +
            "    (SELECT id, tag_desc FROM tag_master) tm ON stm.tag_id = tm.id WHERE sm.story_status = 2 GROUP BY tm.id ORDER BY story_count DESC", nativeQuery = true)
    List<Object[]> getStoryTagCount(int userId);
    @Query(value = "SELECT COUNT(sm.id) - (SELECT COUNT(trigger_id) FROM user_trigger_map WHERE user_id = ?) as story_count,\n" +
            "    tm.id, tm.tag_desc_hi FROM story_master sm JOIN story_tag_map stm ON stm.story_id = sm.id JOIN\n" +
            "    (SELECT id, tag_desc_hi FROM tag_master) tm ON stm.tag_id = tm.id WHERE sm.story_status = 2 GROUP BY tm.id ORDER BY story_count DESC", nativeQuery = true)
    List<Object[]> getStoryTagCountForHindi(int userId);
    List<StoryTag> findAllByStory_StoryId(int storyId);
    @Query(value = "SELECT COUNT(sm.id) as story_count,\n" +
            "tm.id, tm.tag_desc FROM story_master sm JOIN story_tag_map stm ON stm.story_id = sm.id JOIN (SELECT id, tag_desc FROM tag_master) tm ON stm.tag_id = tm.id WHERE sm.story_status = 2 GROUP BY tm.id ORDER BY story_count DESC;", nativeQuery = true)
    List<Object[]> getStoryTagCountForVisitor();

    @Query(value = "SELECT COUNT(sm.id) as story_count,\n" +
            "tm.id, tm.tag_desc_hi FROM story_master sm JOIN story_tag_map stm ON stm.story_id = sm.id JOIN (SELECT id, tag_desc_hi FROM tag_master) tm ON stm.tag_id = tm.id WHERE sm.story_status = 2 GROUP BY tm.id ORDER BY story_count DESC;", nativeQuery = true)
    List<Object[]> getStoryTagCountForVisitorHindi();
}
