package in.lattice.baatcheet.user.repository;
import in.lattice.baatcheet.user.entity.SubmissionPrompts;
import in.lattice.baatcheet.user.entity.UserSubmission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
public interface SubmissionPromptRepository extends JpaRepository<SubmissionPrompts, Integer> {
    List<SubmissionPrompts> findByUserSubmission_SubmissionId(int submissionId);
    List<SubmissionPrompts> findByUserSubmission(UserSubmission userSubmission);
    @Query(value = "SELECT * FROM submission_prompts where submission_id = ? and question_order = ? order by updated_on desc limit 1", nativeQuery = true)
    SubmissionPrompts existingPrompt(int submissionId, int questionOrder);
    @Query(value = "SELECT user_id FROM baatcheet.user_submission where submission_id = ?",nativeQuery = true)
    Integer userId(int submissionId);
}