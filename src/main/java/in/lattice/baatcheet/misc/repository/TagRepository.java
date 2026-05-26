package in.lattice.baatcheet.misc.repository;


import in.lattice.baatcheet.misc.entity.Tags;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface TagRepository extends JpaRepository<Tags,Integer> {

    List<Tags> findAllByIsActive(boolean value);

    @Modifying
    @Transactional
    @Query(value = "DELETE FROM story_tag_map WHERE story_id =:storyId AND tag_id IN :tagIds", nativeQuery = true)
    void removeTagsFromStory(@Param("storyId") int storyId, @Param("tagIds") List<Integer> tagIds);

    @Query(value = "SELECT MAX(ut_id) FROM story_tag_map", nativeQuery = true)
    Integer findMaxId();

    @Query(value = "SELECT DISTINCT s.id from story_master s JOIN story_tag_map stm on s.id=stm.story_id " +
            "WHERE tag_id IN :tagIds ORDER BY s.id", nativeQuery = true)
    List<Integer> findStoryWithTagIds(@Param("tagIds") List<Integer> tagIds);

    @Modifying
    @Transactional
    @Query(value = "INSERT INTO story_tag_map (ut_id, tag_id, story_id) VALUES (:id, :tagId, :storyId)", nativeQuery = true)
    void insertTagIntoStory(@Param("id") int id, @Param("tagId") int tagId, @Param("storyId") int storyId);

}
