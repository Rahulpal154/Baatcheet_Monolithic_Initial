package in.lattice.baatcheet.user.repository;
import in.lattice.baatcheet.user.entity.UserSubmission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
public interface UserSubmissionRepository extends JpaRepository<UserSubmission, Integer> {
    @Query(value = "select * from user_submission order by author_id desc limit 1", nativeQuery = true)
    UserSubmission getAuthor();
    @Query(value = "select count(submission_id) as story_submitted from user_submission where user_id = ? and story_status != 5",nativeQuery = true)
    int getSubmittedStoriesCount(int userId);

    @Query(value = "select * from user_submission where user_id = ? and story_status = 5 order by updated_on desc limit 1",nativeQuery = true)
    UserSubmission getDraftSubmissionByUserId(int userId);

    @Query(value = "select * from user_submission where user_id = ?1 and submission_id = ?2 ",nativeQuery = true)
    UserSubmission findSubmissionByUserIdAndSubmissionId(int userId, int submissionId);
    @Query(value = "select * from user_submission where visitor_id = ?1 and submission_id = ?2 ",nativeQuery = true)
    UserSubmission findSubmissionByVisitorIdAndSubmissionId(int visitorId, int submissionId);
    @Query(value = "select * from user_submission where submission_id = ?1 ",nativeQuery = true)
    UserSubmission findSubmissionBySubmissionId(int submissionId);

    @Query(value = "select * from user_submission where user_id = ? ",nativeQuery = true)
    List<Object[]> findSubmissionByUserId(int userId);
    @Query(nativeQuery = true, value = "select * from submission_prompts where submission_id = ?")
    List<Object[]> findPromptBySubmissionId(int submissionId);
    @Query(nativeQuery = true, value = "select * from user_submission where user_id = ? order by created_on desc limit 1")
    UserSubmission findAuthor(int userId);
}
