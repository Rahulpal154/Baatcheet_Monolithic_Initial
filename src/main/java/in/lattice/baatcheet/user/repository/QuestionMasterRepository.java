package in.lattice.baatcheet.user.repository;

import in.lattice.baatcheet.user.entity.QuestionMaster;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface QuestionMasterRepository extends JpaRepository<QuestionMaster, Integer> {
    @Query(value = "select * from question_master where question_module = ?", nativeQuery = true)
    List<QuestionMaster> findAllByQuestionModuleEnum(int module);
    @Query(value = "select * from question_master where question_module = ? and question_id not in(select distinct question_id from note_prompts left join user_notes using(note_id) where user_id = ? and question_id != \"\")", nativeQuery = true)
    List<QuestionMaster> findAllUnansweredPredefinedQuestion(int module, Integer userId);
    @Query(value = "select * from question_master where question_module = ?", nativeQuery = true)
    List<QuestionMaster> findAllUnansweredPredefinedQuestionByModule(int module);
    @Query(value = "select * from question_master where question_module = ? and question_id not in(select distinct question_id from submission_prompts left join user_submission using(submission_id) where user_id = ? and question_id != \"\")", nativeQuery = true)
    List<QuestionMaster> findAllUnansweredPredefinedQuestionForSubmission(int module, Integer userId);

    @Query(value = "select placeholder_text_en,placeholder_text_hi from question_master where question_module = ?",nativeQuery = true)
    List<Object[]> findPlaceHolderText(int module);

}
