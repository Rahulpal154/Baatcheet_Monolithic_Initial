package in.lattice.baatcheet.user.repository;

import in.lattice.baatcheet.user.entity.TagsUserMap;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
public interface TagsRepository extends JpaRepository<TagsUserMap, Integer> {
    @Modifying
    @Query(value = "DELETE FROM user_tag_map WHERE user_id = :userId", nativeQuery = true)
    void deleteTagByUserId(@Param("userId") int userId);
    @Query(value = "select tag_desc from tag_master", nativeQuery = true)
    List<String> getTags();
    @Query(value = "SELECT * FROM user_tag_map WHERE user_id = ? LIMIT 1", nativeQuery = true)
    Optional<TagsUserMap> findByUserId(int id);
    @Query(value = "SELECT count(sm.id) as story_count,tm.id, tm.tag_desc FROM story_master sm JOIN story_tag_map stm ON stm.story_id = sm.id JOIN (SELECT id , tag_desc FROM tag_master) tm ON stm.tag_id = tm.id group by tm.id", nativeQuery = true)
    List<Object[]> getStoryTagCount();

    @Query(value = "select tag_desc from tag_master where id=?", nativeQuery = true)
    String getTagNameInEnglish(int tagId);

    @Query(value = "select tag_desc_hi from tag_master where id=?", nativeQuery = true)
    String getTagNameInHindi(int tagId);

    @Query(value = "select trigger_desc from trigger_master where id=?", nativeQuery = true)
    String getTriggerNameInEnglish(int triggerId);

    @Query(value = "select trigger_desc_hi from trigger_master where id=?", nativeQuery = true)
    String getTriggerNameInHindi(int triggerId);
}
