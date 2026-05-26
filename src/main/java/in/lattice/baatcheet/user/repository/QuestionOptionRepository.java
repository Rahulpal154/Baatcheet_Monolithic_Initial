package in.lattice.baatcheet.user.repository;
import in.lattice.baatcheet.user.entity.QuestionMaster;
import in.lattice.baatcheet.user.entity.QuestionOption;
import in.lattice.baatcheet.user.entity.StoryBasedReflections;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
public interface QuestionOptionRepository extends JpaRepository<QuestionOption, Integer> {
    List<QuestionOption> findByStoryBasedReflections(StoryBasedReflections savedReflections);
    List<QuestionOption> findAll();
    @Query(value = "select option_id, option_text from question_option WHERE question_id = ?", nativeQuery=true)
    List<?> getOptions(int questionId);
    List<QuestionOption> findByQuestionMaster(QuestionMaster questionId);
}
