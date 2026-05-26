package in.lattice.baatcheet.user.repository;

import in.lattice.baatcheet.user.entity.TagsUserMap;
import in.lattice.baatcheet.user.entity.TriggersUserMap;
import in.lattice.baatcheet.user.entity.UserEntity;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
public interface UserRepository extends JpaRepository<UserEntity, Integer> {

    @Query(value = "SELECT COUNT(*) FROM user_master WHERE user_email = ?1 AND is_email_login = ?2", nativeQuery = true)
    Integer countByUserEmail(String userEmail, boolean isEmailLogin);
    @Query(value = "SELECT COUNT(*) FROM user_master WHERE user_mobile = ?1 AND is_email_login = ?2", nativeQuery = true)
    Integer countByUserMobile(long userMobile, boolean isEmailLogin);
    @Query(value = "SELECT COUNT(*) FROM user_master WHERE user_mobile = ?1 order by created_on desc limit 1", nativeQuery = true)
    Integer countByUserMobileForEmailLogin(long userMobile);
    @Query(value = "SELECT COUNT(*) FROM user_master WHERE user_email = ?1 order by created_on desc limit 1", nativeQuery = true)
    Integer countByUserEmailForMobileLogin(String userEmail);
    List<TagsUserMap> findTagsByUserId(int userId);
    List<TriggersUserMap> findTriggerByUserId(int userId);
    @Query(value = "SELECT * FROM user_notes where user_id =?",nativeQuery = true)
    List<Object[]> noteIds(int userId);
    @Query(value = "SELECT * FROM user_notes where user_id =?", nativeQuery = true)
    Optional<List<Object[]>> checkNotes(int userId);
    @Modifying
    @Transactional
    @Query(value = "DELETE FROM user_notes WHERE user_id = ?", nativeQuery = true)
    void deleteNotesByUserId(int userId);
    @Modifying
    @Transactional
    @Query(value = "DELETE FROM note_prompts WHERE note_id =  ?", nativeQuery = true)
    void deleteNotePromptByNoteId(int noteId);
    @Query(value = "SELECT * FROM user_submission where user_id =?",nativeQuery = true)
    List<Object[]> submissionIds(int userId);
    @Query(value = "SELECT * FROM user_submission where user_id =?", nativeQuery = true)
    Optional<List<Object[]>> checkSubmissions(int userId);
    @Modifying
    @Transactional
    @Query(value = "DELETE FROM user_submission WHERE user_id = ?", nativeQuery = true)
    void deleteSubmissionByUserId(int userId);
    @Modifying
    @Transactional
    @Query(value = "DELETE FROM submission_prompts WHERE submission_id =  ?", nativeQuery = true)
    void deleteSubmissionPromptBySubmissionId(int noteId);
    @Query(value = "SELECT * FROM user_reaction_map where user_id = ?", nativeQuery = true)
    Optional<List<Object[]>> checkStoriesReaction(int userId);
    @Modifying
    @Transactional
    @Query(value = "DELETE FROM user_reaction_map WHERE user_id = ?", nativeQuery = true)
    void deleteStoryReaction(int userId);
    @Query(value = "SELECT * FROM user_story_interaction where user_id = ?", nativeQuery = true)
    Optional<List<Object[]>> checkStoriesUserInteraction(int userId);
    @Modifying
    @Transactional
    @Query(value = "DELETE FROM user_story_interaction WHERE user_id = ?", nativeQuery = true)
    void deleteStoryUserInteraction(int userId);
    @Query(value = "SELECT * FROM user_story_map where user_id = ?", nativeQuery = true)
    Optional<List<Object[]>> checkSaveStoryAndReacts(int userId);
    @Modifying
    @Transactional
    @Query(value = "DELETE FROM user_story_map WHERE user_id = ?", nativeQuery = true)
    void deleteSaveStoryAndReacts(int userId);
    @Query(value = "SELECT * FROM users_feedback where user_id = ?", nativeQuery = true)
    Optional<List<Object[]>> checkUserFeedback(int userId);
    @Modifying
    @Transactional
    @Query(value = "DELETE FROM users_feedback WHERE user_id = ?", nativeQuery = true)
    void deleteUserFeedback(int userId);
    @Query(value = "SELECT * FROM story_reflections where user_id = ?", nativeQuery = true)
    Optional<List<Object[]>> checkStoryReflections(int userId);
    @Modifying
    @Transactional
    @Query(value = "DELETE FROM story_reflections WHERE user_id = ?", nativeQuery = true)
    void deleteStoryReflections(int userId);
    @Query(value = "SELECT * FROM story_based_reflections_media_link where story_based_reflections_reflection_id = ?", nativeQuery = true)
    Optional<List<Object[]>> checkStoryMediaLink(int reflectionId);
    @Modifying
    @Transactional
    @Query(value = "DELETE FROM story_based_reflections_media_link WHERE story_based_reflections_reflection_id = ?", nativeQuery = true)
    void deleteStoryMediaLink(int reflectionId);

    @Query(nativeQuery = true, value = "Select preferred_language from user_master where user_id = ?")
    Byte getUserLanguage(int userId);
  
    @Modifying
    @Query(value = "SET FOREIGN_KEY_CHECKS=0", nativeQuery = true)
    @Transactional
    void foreignKeyCheckDisable();
  
    @Modifying
    @Query(value = "SET FOREIGN_KEY_CHECKS=1", nativeQuery = true)
    @Transactional
    void foreignKeyCheckEnable();
  
    @Query(value = "SELECT question_id, answer_text FROM story_reflections where user_id = ?1 and story_id = ?2", nativeQuery = true)
    Optional<List<Object[]>> getStoryReflectionByStoryId(int userId, int storyId);

    @Query(value = "SELECT distinct story_id FROM story_reflections where user_id = ?", nativeQuery = true)
    List<Integer> getStoryIdFromSBR(int userId);

    @Query(value = "Select option_text from question_option where option_id=?", nativeQuery = true)
    String fetchOptionName(int optionId);
    Optional<UserEntity> findByUserEmail(String email);
    Optional<UserEntity> findByUserMobile(Long mobile);
    Optional<UserEntity> findByUserName(String identifier);

    @Query(nativeQuery = true, value = "select user_avatar from user_master where user_id = ?")
    String getUserAvatar(int userId);

}
