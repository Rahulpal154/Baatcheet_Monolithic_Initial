package in.lattice.baatcheet.story.repository;

import in.lattice.baatcheet.story.entity.StoryTrigger;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StoryTriggerRepository extends JpaRepository<StoryTrigger,Integer> {
    @Query(value = "select id, trigger_desc from trigger_master where is_active=1",nativeQuery = true)
    List<Object[]> getTrigger();
    List<StoryTrigger> findAllByStory_StoryId(int storyId);
    @Query(value = "select tm.id, tm.trigger_desc from user_trigger_map utm join trigger_master tm on tm.id = utm.trigger_id where user_id = ?", nativeQuery = true)
    List<Object[]> getUserTriggers(int userId);
    @Query(value = "select id, trigger_desc_hi from trigger_master where is_active=1",nativeQuery = true)
    List<Object[]> getTriggerInHindi();

    @Query(value = "select tm.id from user_trigger_map utm join trigger_master tm on tm.id = utm.trigger_id where user_id = ?", nativeQuery = true)
    List<Object[]> getUserTriggersIds(int userId);
    @Query(value = "select tm.id from user_trigger_map utm join trigger_master tm on tm.id = utm.trigger_id where visitor_id = ?", nativeQuery = true)
    List<Object[]> getUserTriggersIdsForVisitor(String visitorId);
}
