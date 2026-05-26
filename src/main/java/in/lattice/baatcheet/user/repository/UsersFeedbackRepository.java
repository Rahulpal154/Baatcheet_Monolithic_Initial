package in.lattice.baatcheet.user.repository;

import in.lattice.baatcheet.user.entity.UsersFeedback;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UsersFeedbackRepository extends JpaRepository<UsersFeedback, Integer> {

    List<UsersFeedback> findByUserId(int userId);

    @Query(nativeQuery = true, value = "SELECT u.user_id, u.user_name, f.feedback_section, f.feedback_type, f.comments, f.created_at FROM users_feedback f \n" +
            "JOIN user_master u ON f.user_id = u.user_id \n" +
            "WHERE :searchKeyword IS NULL OR LOWER(f.comments) LIKE LOWER(CONCAT('%', :searchKeyword, '%'))\n" +
            "OR LOWER(u.user_name) LIKE LOWER(CONCAT('%', :searchKeyword, '%'))")
    Page<Object[]> searchFeedbackByKeyWord(@Param("searchKeyword") String searchKeyword, Pageable pageable);

    @Query(nativeQuery = true, value = "SELECT u.user_id, u.user_name, f.feedback_section, f.feedback_type, f.comments, f.created_at FROM users_feedback f \n" +
            "JOIN user_master u ON f.user_id = u.user_id \n" +
            "WHERE (:searchKeyword IS NULL OR LOWER(f.comments) LIKE LOWER(CONCAT('%', :searchKeyword, '%'))\n" +
            "OR LOWER(u.user_name) LIKE LOWER(CONCAT('%', :searchKeyword, '%'))) AND f.user_id = :userId")
    Page<Object[]> searchFeedbackByUserIdandKeyWord(@Param("searchKeyword") String searchKeyword, int userId, Pageable pageable);

    @Query(nativeQuery = true, value = "SELECT u.user_id, u.user_name, f.feedback_section, f.feedback_type, f.comments, f.created_at FROM users_feedback f \n" +
            "Left JOIN user_master u ON f.user_id = u.user_id ORDER BY f.created_at DESC")
    List<Object[]> getAllFeedbackSortedByCreatedAt();

    @Query(nativeQuery = true, value = "SELECT u.user_id, u.user_name, f.feedback_section, f.feedback_type, f.comments, f.created_at FROM users_feedback f \n" +
            "JOIN user_master u ON f.user_id = u.user_id where f.user_id = :userId ORDER BY f.created_at DESC")
    List<Object[]> getAllFeedbackByUserIdSortedByCreatedAt(int userId);

}
