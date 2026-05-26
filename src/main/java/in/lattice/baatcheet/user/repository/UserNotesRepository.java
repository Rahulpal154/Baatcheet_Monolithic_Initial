package in.lattice.baatcheet.user.repository;

import in.lattice.baatcheet.user.entity.UserNotes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.sql.Timestamp;
import java.util.List;

public interface UserNotesRepository extends JpaRepository<UserNotes, Integer> {
    UserNotes findByUserId(int userId);
    @Query(nativeQuery = true, value = "SELECT * FROM user_notes where user_id =?")
    UserNotes getNotes(Integer userId);
    @Query(nativeQuery = true, value = "SELECT count(*) as count FROM note_prompts where note_id = ?")
    Integer noteCount(int noteId);
    @Query(nativeQuery = true, value = "SELECT updated_on as updatedOn FROM note_prompts where note_id = ? order by updated_on desc limit 1")
    Timestamp getUpdatedOn(int noteId);
    @Query(nativeQuery = true, value = "select count(question_id) as questionnairesCount from story_reflections where user_id = ? and story_id = ?")
    Integer getReflectionCount(int userId, int storyId);
    @Query(nativeQuery = true, value = "SELECT distinct(story_id) FROM story_reflections where user_id = ?")
    List<Integer> getStoryId(int userId);
    @Query(nativeQuery = true, value = "select updated_on from story_reflections where user_id = ? and story_id = ? order by updated_on desc limit 1")
    Timestamp getReflectionUpdateTime(int userId, int storyId);
    @Query(nativeQuery = true, value = "select title from story_master where id = ?")
    String storyTitle(int storyId);
    @Query(nativeQuery = true, value = "select distinct regional_title from story_details where story_id=?1 and language=?2")
    String fetchRegionalTitle(int storyId, int language);
    @Query(nativeQuery = true, value = "SELECT submission_id, story_title, updated_on FROM user_submission where user_id = ? and story_status = 0")
    List<Object[]> submission(int userId);
}
