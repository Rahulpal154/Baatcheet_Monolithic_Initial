package in.lattice.baatcheet.author.repository;


import in.lattice.baatcheet.author.entity.Author;
import in.lattice.baatcheet.story.dto.AuthorDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface AuthorRepository extends JpaRepository<Author, Integer> {
    @Query(value = "SELECT location FROM location_master where location_id = ?", nativeQuery = true)
    String getCityName(int locationId);
    @Query(nativeQuery = true, value = "select count(*) from story_master where author_id = ?")
    int findStoryCount(int authorId);
    @Query(nativeQuery = true, value = "select count(*) from user_submission where author_id = ?1")
    int findSubmissionCount(int authorId);
    @Query(nativeQuery = true, value = "select * from authors where author_id = ?")
    AuthorDTO findByStoryId(Integer authorId);
    @Query(nativeQuery = true, value = "select location from location_master where location_id IN (:ids)")
    List<String> locationNameList(List<Integer> ids);
    @Query(nativeQuery = true, value = "select location from location_master where location_id = ?")
    String locationName(Integer locationId);
}