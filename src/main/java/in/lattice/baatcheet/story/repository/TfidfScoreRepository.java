package in.lattice.baatcheet.story.repository;
import in.lattice.baatcheet.story.entity.TFIDFScore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
public interface TfidfScoreRepository extends JpaRepository<TFIDFScore,Integer> {
    @Query(value = "select story_id from story_trigger_map where trigger_id not in :triggerIds", nativeQuery = true)
    List<Integer> matchingStoryIds(@Param("triggerIds") List<Integer> triggerIds);
    @Query(value = "SELECT story_id, story_type FROM story_type_map", nativeQuery = true)
    List<Object[]> findAllStoryTypes();
    @Query(value = "SELECT stm.story_id, tag_id, tag_desc, stm2.story_id,trigger_id, trigger_desc FROM story_tag_map stm join tag_master tm on tm.id = stm.tag_id join story_trigger_map stm2 join trigger_master tm2 on tm2.id = stm2.trigger_id",nativeQuery = true)
    List<Object[]> storyTags();
    @Query(value = "SELECT story_id ,trigger_id, trigger_desc FROM story_trigger_map stm join trigger_master tm on tm.id = stm.trigger_id",nativeQuery = true)
    List<Object[]> storyTriggers();
    @Query(value = "select author_id, author_avatar, author_age, author_country_id,author_gender_id, author_state_id, author_city_id from authors", nativeQuery = true)
    List<Object[]> authorDetails();
    @Query(value = "select location from location_master where location_id = ? ", nativeQuery = true)
    String location(int locationId);
    @Query(nativeQuery = true, value = "select story_id from tfidf_scores group by story_id")
    List<Integer> allAddedStoryIds();
    @Query(nativeQuery = true, value = "SELECT term FROM tfidf_scores where term LIKE LOWER(CONCAT('%', :term, '%')) and story_id = :storyId")
    List<String> term(@Param("term") String term, @Param("storyId") int storyId);
}
