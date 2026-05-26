package in.lattice.baatcheet.user.repository;
import in.lattice.baatcheet.user.entity.SavedStoryEntity;
import in.lattice.baatcheet.user.enums.ReactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
public interface SavedStoryRepository extends JpaRepository<SavedStoryEntity, Integer> {
    Optional<SavedStoryEntity> findByUserIdAndStoryId(Integer userId, Integer storyId);
    Optional<SavedStoryEntity> findByStoryId(Integer storyId);
    @Query(value = "select count(reaction_type) as total_reaction_count from user_reaction_map where user_id = ?", nativeQuery = true)
    int getTotalReactCount(int userId);
    @Query(value = "select count(distinct(reaction_type)) from user_reaction_map where reaction_type = 2 and user_id = ?", nativeQuery = true)
    int getHelpfulReactionCount(int userId);
    @Query(value = "select count(distinct(reaction_type)) from user_reaction_map where reaction_type = 0 and user_id = ?", nativeQuery = true)
    int getHopefulReactionCount(int userId);
    @Query(value = "select count(distinct(reaction_type)) from user_reaction_map where reaction_type = 1 and user_id = ?", nativeQuery = true)
    int getInspiringReactionCount(int userId);
    @Query(value = "select count(distinct(reaction_type)) from user_reaction_map where reaction_type = 3 and user_id = ?", nativeQuery = true)
    int getRelatableReactionCount(int userId);
    @Query(value = "select count(distinct(reaction_type)) from user_reaction_map where reaction_type = 4 and user_id = ?", nativeQuery = true)
    int getEmotionalReactionCount(int userId);
    @Query(nativeQuery = true, value = "select get_location(?)")
    List<String> getLocation(int locationId);
    @Query(nativeQuery = true, value = "select story_id from user_story_map where story_id = ?")
    Optional<Integer> getStoryId(int storyId);
    @Query(value = "select regional_desc from story_details where story_id = ? and language = ? limit 1", nativeQuery = true)
    String storyDesc(int storyId, byte userLanguage);
    @Query(value = "select regional_title from story_details where story_id = ? and language = ? limit 1", nativeQuery = true)
    String getRegionalTitle(int storyId, byte userLanguage);
    @Query(value = "select author_name_hi from authors where author_id = ?", nativeQuery = true)
    String authorNameHindi(int authorId);

    @Query(value = "SELECT story_id FROM baatcheet.user_story_interaction where user_id = ?", nativeQuery = true)
    List<Integer> getStoryIdFromInteraction(int userId);

    @Query(value = "Select reaction_type from user_reaction_map urm\n" +
            "join section_master s using(section_id)\n" +
            "join story_details sd using(story_details_id)\n" +
            "join story_master sm on sm.id = sd.story_id\n" +
            "where sm.id = ?1 and sd.language=0 and urm.user_id=?2", nativeQuery = true)
    List<Integer> getReactionType(int storyId, int userId);

    @Query(value = "SELECT s.* from story_master as s inner join user_story_map as usm on s.id = usm.story_id WHERE usm.user_id =:userId and story_status=2", nativeQuery = true)
    List<Object> findSavedStoriesByUserId(@Param("userId") int userId);

}