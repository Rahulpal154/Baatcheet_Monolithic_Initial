package in.lattice.baatcheet.user.repository;
import in.lattice.baatcheet.user.entity.SubmissionFeedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
public interface SubmissionFeedbackRepository extends JpaRepository<SubmissionFeedback, Integer> {
    @Query(value = "select * from submission_feedback where question_id = ? and submission_id = ?", nativeQuery = true)
    Optional<SubmissionFeedback> getExistingFeedback(int questionId, int submissionId);

    @Query(value = "select * from submission_feedback where submission_id = ?", nativeQuery = true)
    Optional<List<SubmissionFeedback>> findBySubmissionId(int submissionId);
}
