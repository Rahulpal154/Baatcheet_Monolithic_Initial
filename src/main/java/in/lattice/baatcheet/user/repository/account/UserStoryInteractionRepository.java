package in.lattice.baatcheet.user.repository.account;

import in.lattice.baatcheet.user.entity.account.UserStoryInteraction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
public interface UserStoryInteractionRepository extends JpaRepository<UserStoryInteraction, Integer> {
    @Query(value = "SELECT count(story_id) AS readStory FROM user_story_interaction WHERE user_id = ?", nativeQuery = true)
    int countByStoryId(int userId);
    @Query(value = "SELECT * FROM user_story_interaction WHERE user_id = ? order by updated_on desc limit 12", nativeQuery = true)
    List<Object[]> recentlyAddedStory(int userId);
    @Query(value = "select sm.id, sm.title, sm.keywords, am.author_name, am.author_avatar, am.author_gender_id, am.author_age, am.author_country_id, sm.read_time, am.location_name, am.author_name_hi from story_master sm join authors am using(author_id) where sm.id = ?", nativeQuery = true)
    List<Object[]> getStories(int storyId);
    @Query(nativeQuery = true, value = "select * from user_story_interaction where user_id = ? and story_id = ?")
    Optional<UserStoryInteraction> findByStoryId(int userId, int storyId);
    @Query(nativeQuery = true, value = "select * from user_story_interaction where visitor_id = ? and story_id = ?")
    Optional<UserStoryInteraction> findByStoryIdAndVisitorId(String visitorId, int storyId);
    @Query(value = "Select tm.id, tm.tag_desc from story_tag_map as stm join tag_master as tm on tm.id = stm.tag_id where story_id = ?", nativeQuery = true)
    List<Object[]> getTagsOfStories(Integer integer);
}
