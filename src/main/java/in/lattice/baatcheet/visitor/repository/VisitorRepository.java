package in.lattice.baatcheet.visitor.repository;
import in.lattice.baatcheet.visitor.entity.Visitor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
public interface VisitorRepository extends JpaRepository<Visitor, Integer> {
    @Query(value = "SELECT trigger_id FROM user_trigger_map WHERE visitor_id = ?", nativeQuery = true)
    List<Integer> findTriggerIdsByVisitorId(String visitorId);
    @Modifying
    @Query(nativeQuery = true, value = "delete from user_trigger_map where visitor_id = ? and story_id = ?")
    void deleteMarkAsReadForVisitor(String visitorId, int storyId);
    @Query(nativeQuery = true, value = "select * from user_trigger_map where visitor_id = ?")
    Optional<List<Object>> checkAvailableTriggerForVisitor(String visitorId);
    @Query(nativeQuery = true, value = "select * from user_story_interaction where visitor_id = ?")
    Optional<List<Object>> checkAvailableStoryForVisitor(String visitorId);
    @Modifying
    @Query(nativeQuery = true, value = "delete from user_trigger_map where visitor_id = ? and trigger_id = ?")
    void deleteTriggerUsingVisitorId(String visitorId, int triggerId);

    @Query(nativeQuery = true, value = "Select preferred_language from visitor_master where id = ?")
    Byte getVisitorLanguage(int visitorId);
    @Query(value = "SELECT * FROM visitor_master WHERE created_at <= :cutoffDate", nativeQuery = true)
    List<Visitor> findInactiveVisitors(@Param("cutoffDate") LocalDate cutoffDate);
}
