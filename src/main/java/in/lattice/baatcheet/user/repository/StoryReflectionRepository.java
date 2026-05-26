package in.lattice.baatcheet.user.repository;
import in.lattice.baatcheet.user.dto.QuestionOptionDTO;
import in.lattice.baatcheet.user.entity.QuestionOption;
import in.lattice.baatcheet.user.entity.StoryBasedReflections;
import in.lattice.baatcheet.user.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
public interface StoryReflectionRepository extends JpaRepository<StoryBasedReflections, Integer> {
    @Query("SELECT s FROM StoryBasedReflections s WHERE s.storyId = :storyId AND s.questionMaster.questionId = :questionId")
    Optional<StoryBasedReflections> findByStoryIdAndQuestionId(@Param("storyId") int storyId, @Param("questionId") int questionId);
    @Query(value = "SELECT * FROM story_reflections  WHERE user_id = ? AND story_id = ?", nativeQuery = true)
    List<StoryBasedReflections> findByUserIdAndStoryId(int userId, int storyId);
    @Query("SELECT s FROM StoryBasedReflections s WHERE s.userEntity.userId = :userId AND s.storyId = :storyId AND s.questionMaster.questionId = :questionId")
    Optional<StoryBasedReflections> findByUserIdAndStoryIdAndQuestionId(int userId, int storyId, int questionId);
    @Query(value = "SELECT SUM(reflection_count) AS sum_of_reflection_count FROM story_reflections WHERE user_id = ? AND story_id = ?", nativeQuery = true)
    Integer getReflectionsCount(int userId, int storyId);
    @Query(value = "select count(question_id) as questionnairesCount from story_reflections where user_id = ?",nativeQuery = true)
    Integer getTotalReflectionCount(int userId);
    @Query(value = "select count(distinct story_id) AS story_reflected_on from story_reflections where user_id = ?", nativeQuery = true)
    int getCountOfStoryReflectedOn(int userId);
}