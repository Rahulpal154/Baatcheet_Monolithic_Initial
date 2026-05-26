package in.lattice.baatcheet.user.repository;


import in.lattice.baatcheet.author.entity.Author;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
public interface AuthorsRepository extends JpaRepository<Author, Integer> {
    @Query(value = "select * from authors where author_type = 1 and users_id = ? order by author_id desc  limit 1", nativeQuery = true)
    Author getRecentlyCreatedAuthor(int userId);
    @Query(value = "select * from authors where users_id = ? order by author_id desc  limit 1", nativeQuery = true)
    Author getAuthor(int userId);
    @Query(value = "SELECT COUNT(*) AS story_count FROM authors sa JOIN story_master sm ON sa.author_id = sm.author_id WHERE sa.users_id = ?", nativeQuery = true)
    int publishStoryCount(int userId);
    @Query(value = "SELECT sm.title, sm.story_desc, sm.created_on, sm.updated_on, sm.story_status, sm.id FROM authors sa JOIN story_master sm ON sa.author_id = sm.author_id WHERE sa.users_id = ? AND sm.story_status = 2", nativeQuery = true)
    List<Object[]> publishStories(int userId);
    @Query(value = "select story_title, story_description, created_on, updated_on, story_status, submission_id from user_submission where user_id = ? and story_status != 5", nativeQuery = true)
    List<Object[]> submittedStories(int userId);
    @Query(value = "SELECT distinct sa.author_id, sm.title, sm.created_on, sm.updated_on, sm.story_status, sm.id, sm.read_time, group_concat(tm.tag_desc)as tag_desc, sm.original_language FROM authors sa JOIN story_master sm ON sa.author_id = sm.author_id \n" +
            "JOIN story_tag_map stm ON stm.story_id = sm.id JOIN (SELECT id , tag_desc FROM tag_master) tm ON stm.tag_id = tm.id WHERE sa.author_id = ? GROUP BY sm.id, sm.title, sm.created_on, sm.updated_on, sm.story_status, sm.read_time, sm.original_language", nativeQuery = true)
    List<Object[]> getStories(int authorId);
    @Query(value = "SELECT language from story_details WHERE story_id = ?", nativeQuery = true)
    List<Object[]> getStoryLanuages(int storyId);
    @Query(value = "select sm.id from story_master sm  join authors sa on sa.author_id = sm.author_id where sa.author_id = ?", nativeQuery = true)
    List<Integer> getStoryId(int authorId);
    @Query(value = "SELECT tm.id, tm.tag_desc FROM authors sa JOIN story_master sm ON sa.author_id = sm.author_id JOIN story_tag_map stm ON stm.story_id = sm.id JOIN (SELECT id , tag_desc FROM tag_master) tm ON stm.tag_id = tm.id WHERE sa.author_id = ? and story_id = ?", nativeQuery = true)
    List<Object[]> getTags(int authorId, int storyId);
    @Query(value = "SELECT tm.id, tm.tag_desc_hi FROM authors sa JOIN story_master sm ON sa.author_id = sm.author_id JOIN story_tag_map stm ON stm.story_id = sm.id JOIN (SELECT id , tag_desc_hi FROM tag_master) tm ON stm.tag_id = tm.id WHERE sa.author_id = ? and story_id = ?", nativeQuery = true)
    List<Object[]> getHindiTags(int authorId, int storyId);
    @Query(value = "select community_id from author_community_map where author_id = ?", nativeQuery = true)
    List<Object[]> communityId(int authorId);
    @Query(value = "SELECT location FROM location_master where location_id = ?", nativeQuery = true)
    String getLocationName(int locationId);
    @Query(nativeQuery = true, value = "SELECT count(author_type) as count FROM authors where users_id =?")
    Integer authorType(int userId);
    @Query(value = "select community_id from user_community_map where user_id = ?", nativeQuery = true)
    List<Object[]> userCommunity(int userId);
}
