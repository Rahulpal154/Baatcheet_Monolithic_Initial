package in.lattice.baatcheet.misc.repository;


import in.lattice.baatcheet.misc.entity.Triggers;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface TriggersRepository extends JpaRepository<Triggers,Integer> {

    List<Triggers> findAllByIsActive(boolean value);
    @Modifying
    @Transactional
    @Query(value = "DELETE FROM story_trigger_map WHERE story_id =:storyId AND trigger_id IN :triggerIds", nativeQuery = true)
    void removeTriggersFromStory(@Param("storyId") int storyId, @Param("triggerIds") List<Integer> triggerIds);

    @Query(value = "SELECT MAX(ut_id) FROM story_trigger_map", nativeQuery = true)
    Integer findMaxId();

    @Query(value = "SELECT DISTINCT s.id from story_master s JOIN story_trigger_map stm on s.id=stm.story_id " +
            "WHERE trigger_id IN :triggerIds ORDER BY s.id", nativeQuery = true)
    List<Integer> findStoryWithTriggerIds(@Param("triggerIds") List<Integer> triggerIds);

    @Modifying
    @Transactional
    @Query(value = "INSERT INTO story_trigger_map (ut_id, trigger_id, story_id) VALUES (:id, :triggerId, :storyId)", nativeQuery = true)
    void insertTriggerIntoStory(@Param("id") int id, @Param("triggerId") int triggerId, @Param("storyId") int storyId);
}
