package in.lattice.baatcheet.story.repository;

import in.lattice.baatcheet.story.entity.Story;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;
@Repository
public interface StoryRepository extends JpaRepository<Story, Integer> {
    @Query(value = "SELECT s.* from story_master as s inner join user_story_map as usm on s.id = usm.story_id WHERE usm.user_id =:userId and story_status=2", nativeQuery = true)
    List<Story> findSavedStoriesByUserId(@Param("userId") int userId);
    @Query(value = "SELECT DISTINCT s.* FROM story_master s " +
            "INNER JOIN story_tag_map st ON s.id = st.story_id " +
            "INNER JOIN story_trigger_map stm ON s.id = stm.story_id " +
            "WHERE stm.trigger_id IN :triggerIds", nativeQuery = true)
    List<Story> findStoriesByTriggerIds(@Param("triggerIds") List<Integer> triggerIds);
    @Query(nativeQuery = true, value = "SELECT * FROM story_master where featured_sequence != 0")
    List<Story> findStoriesByFeaturedSequence();
    @Query(nativeQuery = true, value = "SELECT * FROM story_list_view WHERE tag_id IN :tags")
    List<Object[]> findByTagsIn(@Param("tags") List<Integer> tags);
    @Query(nativeQuery = true, value = "SELECT community_id FROM user_community_map WHERE user_id = ?")
    List<Integer> communityIds(int userId);
    @Query(nativeQuery = true, value = "SELECT community_id FROM author_community_map WHERE author_id = ?")
    List<Integer> authorCommunityIds(int userId);
    @Query(nativeQuery = true, value = "select distinct story_id, updated_on from user_story_interaction where user_id = ? order by updated_on desc limit 12")
    Set<Object[]> storyIds(int userId);
    @Query(nativeQuery = true, value = "SELECT distinct story_id FROM story_tag_map where tag_id = ?")
    List<Integer> storyIdByTagId(int tagId);
    @Modifying
    @Query(nativeQuery = true, value = "delete from user_trigger_map where user_id = ?")
    void deleteTriggerUsingUserId(int userId);
    @Modifying
    @Query(nativeQuery = true, value = "INSERT INTO user_trigger_map (trigger_id, user_id, trigger_name) VALUES (:triggerIds, :userId, :triggerName)")
    void insertTrigger(@Param("triggerIds") Integer triggerIds, @Param("userId") int userId, @Param("triggerName") String triggerName);
    @Query(nativeQuery = true, value = "select author_avatar from authors where author_id = ?")
    String getAuthorAvatar(int authorId);
    @Query(nativeQuery = true, value = "select story_id from user_story_map where story_id = ? and user_id = ?")
    Optional<Integer> getStoryId(int storyId, int userId);

    @Query(nativeQuery = true, value = "select story_id from user_story_map where story_id = ?1 and user_id = ?2")
    Optional<Integer> getStoryFromIds(int storyId, int userId);
    @Query(nativeQuery = true, value = "select tag_desc from tag_master where id = ?")
    String getTagName(int tagId);
    @Query(nativeQuery = true, value = "select tag_desc_hi from tag_master where id = ?")
    String getHindiTagName(int tagId);
    @Query(nativeQuery = true, value = "select trigger_desc from trigger_master where id = ?")
    String getTriggerName(int triggerId);
    @Query(nativeQuery = true, value = "select trigger_desc_hi from trigger_master where id = ?")
    String getHindiTriggerName(int triggerId);
    @Query(nativeQuery = true, value = "SELECT * FROM story_list_view")
    List<Object[]> getAllStories();

    @Query(nativeQuery = true, value = "SELECT count(*) FROM user_story_map where user_id = ?1 and story_id = ?2")
    int findByUserIdAndStoryId(int userId, int storyId);
    @Query(nativeQuery = true, value = "SELECT count(*) FROM user_story_map where story_id = ?1")
    Integer findBookmarkedCountByStoryId(Integer storyId);

    @Modifying
    @Transactional
    @Query(nativeQuery = true, value = "delete from user_story_map where story_id = ?")
    void removeStoryFromSavedStories(int storyId);

    @Modifying
    @Transactional
    @Query(nativeQuery = true, value = "delete from user_story_interaction where story_id = ?")
    void removeStoryFromRecentlyViewed(int storyId);
    @Query(value = "select * from story_master where story_status = 2 and id = ?",nativeQuery = true)
    List<Object[]> stories(int id);
    @Query(value = "SELECT * FROM story_master WHERE story_status = 2 AND id IN :ids", nativeQuery = true)
    List<Object[]> storiesByIds(@Param("ids") List<Integer> ids);
    @Query(nativeQuery = true, value = "Select preferred_language from user_master where user_id = ?")
    Byte getUserLanguage(int userId);
    @Query(value = "SELECT trigger_id FROM user_trigger_map where user_id = ?", nativeQuery = true)
    List<Integer> getTriggers(int userId);
    @Query(value = "select author_name_hi from authors where author_id = ?", nativeQuery = true)
    String authorNameHindi(int authorId);
    @Query(value = "SELECT story_id, sum(score) FROM tfidf_scores where term LIKE LOWER(CONCAT('%', :term, '%')) group by story_id", nativeQuery = true)
    List<Object[]> getMatchingStringsByTrigram(@Param("term") String term);
    @Query(value = "SELECT term FROM tfidf_scores where term LIKE LOWER(CONCAT('%', :term, '%'))", nativeQuery = true)
    List<String> getMatchingStrings(@Param("term") String term);
    @Query(value = "select section_content from section_master", nativeQuery = true)
    List<String> sections();
    @Query(value = "SELECT * FROM tfidf_scores where term = ? and field_type = ? and story_id = ?", nativeQuery = true)
    List<Object[]> checkTermExistence(String term, String fieldType, Integer storyId);
    @Query(value = "select section_id from section_master where story_details_id = ?", nativeQuery = true)
    List<Integer> sectionId(int storyDetailId);
    @Query(value = "select regional_desc from story_details where story_id = ? and language = ? limit 1", nativeQuery = true)
    String storyDesc(int storyId, byte language);
    @Query(value = "select regional_title from story_details where story_id = ? and language = ? limit 1", nativeQuery = true)
    String getRegionalTitle(int storyId, byte language);
    @Query(value = "select regional_desc from story_details where story_id = ? limit 1", nativeQuery = true)
    String defaultDescription(int storyId);
    @Query(value = "SELECT story_id FROM tfidf_scores LIMIT 1", nativeQuery = true)
    Integer getFirstStoryIdFromTfidfScores();
    @Query(value = "SELECT id FROM story_master where story_status = 2", nativeQuery = true)
    List<Integer> getAllStoryIdsFromStoryMaster();
    @Query(value = "SELECT * FROM story_master", nativeQuery = true)
    List<Story> getStories();
    @Query(value = "SELECT * FROM story_details", nativeQuery = true)
    List<Object[]> getAllStoryDetails();
    @Query(value = "select * from section_master where story_details_id = ?", nativeQuery = true)
    List<Object[]> getSectionBasedOnDetailId(int detailId);
    @Query(value = "SELECT story_id FROM story_details GROUP BY story_id HAVING COUNT(DISTINCT language) = 2", nativeQuery = true)
    List<Integer> bilingualStoryIds();
    @Query(value = "select * from story_details where story_id = ?", nativeQuery = true)
    List<Object[]> getTitleAndDesc(int storyId);
    @Query(value = "select section_content from section_master", nativeQuery = true)
    List<String> getAllSections();
    @Modifying
    @Query(value = "SET SQL_SAFE_UPDATES = 1", nativeQuery = true)
    @Transactional
    void enableSafeUpdateMode();
    @Modifying
    @Query(value = "SET SQL_SAFE_UPDATES = 0", nativeQuery = true)
    @Transactional
    void disableSafeUpdateMode();
    @Modifying
    @Query(value = "delete from tfidf_scores where story_id = ?", nativeQuery = true)
    @Transactional
    void deleteTfIdfScoreByStoryId(int storyId);

    //fuzzy impl

    @Query("SELECT s FROM Story s WHERE LOWER(s.storyTitle) LIKE %:ngram%")
    List<Story> findByNGram(@Param("ngram") String ngram);

    @Query("SELECT s.storyTitle FROM Story s WHERE s.storyTitle LIKE %:ngram%")
    List<String> getMatchingStringsForFuzzySearch(@Param("ngram") String ngram);

    @Query("SELECT s.id, (LENGTH(s.storyTitle) - LENGTH(REPLACE(s.storyTitle, :ngram, ''))) / LENGTH(:ngram) * 1.0 AS score FROM Story s WHERE s.storyTitle LIKE %:ngram%")
    List<Object[]> getMatchingStringsByNgram(String ngram);

    @Query("""
    SELECT s.storyId, 
           ((LENGTH(COALESCE(s.storyTitle, '')) - LENGTH(REPLACE(COALESCE(s.storyTitle, ''), :ngram, ''))) / LENGTH(:ngram) * 1.0 +
            (LENGTH(COALESCE(s.storyDesc, '')) - LENGTH(REPLACE(COALESCE(s.storyDesc, ''), :ngram, ''))) / LENGTH(:ngram) * 1.0 +
            (LENGTH(COALESCE(s.keywords, '')) - LENGTH(REPLACE(COALESCE(s.keywords, ''), :ngram, ''))) / LENGTH(:ngram) * 1.0 +
            (LENGTH(COALESCE(sec.sectionContent, '')) - LENGTH(REPLACE(COALESCE(sec.sectionContent, ''), :ngram, ''))) / LENGTH(:ngram) * 1.0) AS score
    FROM Story s
    LEFT JOIN s.storyDetails sd
    LEFT JOIN sd.sections sec
    WHERE sd.language = 0 and (COALESCE(s.storyTitle, '') LIKE %:ngram%
       OR COALESCE(s.storyDesc, '') LIKE %:ngram%
       OR COALESCE(s.keywords, '') LIKE %:ngram%
       OR COALESCE(sec.sectionContent, '') LIKE %:ngram%)
    ORDER BY score DESC
""")
    List<Object[]> getMatchingStoriesByNgram(@Param("ngram") String ngram);

    @Query(value = """
    SELECT 
        sm.id,
        sm.title,
        sm.keywords,
        sd.regional_desc,
        sec.section_content
    FROM 
        story_master sm
    LEFT JOIN 
        story_details sd ON sm.id = sd.story_id
    LEFT JOIN 
        section_master sec ON sd.story_details_id = sec.story_details_id
    WHERE 
        sm.id = :storyId and sd.language = 0
""", nativeQuery = true)
    Object[] getStoryDetailsById(@Param("storyId") int storyId);



    @Query(nativeQuery = true, value = "select distinct story_id, updated_on from user_story_interaction where visitor_id = ?1 order by updated_on desc limit 12")
    Set<Object[]> storyIdsForVisitor(String visitorId);
    @Modifying
    @Query(nativeQuery = true, value = "delete from user_trigger_map where visitor_id = ?")
    void deleteTriggerUsingVisitorId(String visitorId);
    @Modifying
    @Query(nativeQuery = true, value = "INSERT INTO user_trigger_map (trigger_id, visitor_id, trigger_name) VALUES (:triggerIds, :visitor_id, :triggerName)")
    void insertTriggerForVisitor(@Param("triggerIds") Integer triggerIds, @Param("visitor_id") String visitorId, @Param("triggerName") String triggerName);
    @Query(nativeQuery = true, value = "select story_id from user_story_interaction where mark_as_read = 1")
    List<Integer> getReadStory();
}