package in.lattice.baatcheet.misc.repository;


import in.lattice.baatcheet.misc.entity.Location;
import in.lattice.baatcheet.misc.enums.Type;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LocationRepository extends JpaRepository<Location,Integer> {

    List<Location> findAllByType(Type type);

    @Query("SELECT l FROM Location l WHERE l.parentId =:parentId")
    List<Location> findLocationByParentId(@Param("parentId") Integer parentId);

    @Query(value = "select author_avatar from authors",nativeQuery = true)
    List<Object[]> authorMediaList();

    @Query(value = "select story_background_card_uri from story_master where story_background_card_uri IS NOT NULL",nativeQuery = true)
    List<Object[]> storyBackgroundCardUri();

    @Query(value = "select section_content from section_master where section_type=2 and section_content IS NOT NULL",nativeQuery = true)
    List<Object[]> getSectionContentMedia();

    @Query(value = "select media_link, media_link_hi from user_submission",nativeQuery = true)
    List<Object[]> getMediaFromUserSubmission();


    @Query(value = "select story_img from user_submission",nativeQuery = true)
    List<Object[]> getStoryImg();

    @Query(value = "select sp_id,media_link from submission_prompts",nativeQuery = true)
    List<Object[]> getSubmissionPromptsMedia();
    @Query(value = "select feedback_id,media_link from submission_feedback",nativeQuery = true)
    List<Object[]> getSubmissionFeedbackMedia();

    @Query(value = "select reflection_id,media_link from story_reflections",nativeQuery = true)
    List<Object[]> getStoryReflectionMedia();

    @Query(value = "select media_link, media_link_hi from user_notes",nativeQuery = true)
    List<Object[]> getMediaFromUserNotes();

    @Query(value = "select prompt_id,media_link from note_prompts",nativeQuery = true)
    List<Object[]> getNotePromptsMedia();
    @Query(value = "select location from location_master where location_id = ?", nativeQuery = true)
    String getLocationName(Integer locationId);

}
