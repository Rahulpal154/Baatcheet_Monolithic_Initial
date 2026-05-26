package in.lattice.baatcheet.user.repository;
import in.lattice.baatcheet.user.entity.TagsUserMap;
import in.lattice.baatcheet.user.entity.TriggersUserMap;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
public interface TriggerRepository extends JpaRepository<TriggersUserMap, Integer> {
    @Modifying
    @Query(value = "DELETE FROM user_trigger_map WHERE user_id = :userId", nativeQuery = true)
    void deleteTriggerByUserId(@Param("userId") int userId);
    @Query(value = "SELECT * FROM user_trigger_map WHERE user_id = ? LIMIT 1", nativeQuery = true)
    Optional<TriggersUserMap> findByUserId(int id);
    @Query(value = "select id, trigger_desc from trigger_master",nativeQuery = true)
    List<Object[]> getTrigger();
    @Query(value = "select tm.id, tm.trigger_desc from user_trigger_map utm join trigger_master tm on tm.id = utm.trigger_id where user_id = ?", nativeQuery = true)
    List<Object[]> getUserTriggers(int userId);

}
