package in.lattice.baatcheet.story.repository;

import in.lattice.baatcheet.story.entity.Section;
import in.lattice.baatcheet.story.enums.ReactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SectionRepository extends JpaRepository<Section,Integer> {

    @Query("SELECT s FROM Section s INNER JOIN s.userReactions ur WHERE ur.userId =:userId")
    List<Section> findReactedSectionsByUserId(@Param("userId") int userId);

    @Query("SELECT s FROM Section s INNER JOIN s.userReactions ur WHERE ur.userId =:userId AND ur.reactionType =:reactionType")
    List<Section> findSectionByReactionType(@Param("userId") int userId, @Param("reactionType") ReactionType reactionType);
    @Query(value = "SELECT * FROM user_story_interaction WHERE user_id = ? ORDER BY user_story_interaction_id DESC", nativeQuery = true)
    List<Object[]> recentlyAddedStory(int userId);
    @Query(value = "select sm.id, sm.title, sm.keywords, am.author_name, am.author_avatar, am.author_gender_id, am.author_age, am.author_country_id from story_master sm join authors am using(author_id) where sm.id = ?", nativeQuery = true)
    List<Object[]> getStories(int storyId);


}
