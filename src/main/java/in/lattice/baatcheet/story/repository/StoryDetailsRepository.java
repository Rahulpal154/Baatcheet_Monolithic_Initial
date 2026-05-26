package in.lattice.baatcheet.story.repository;

import in.lattice.baatcheet.story.entity.Story;
import in.lattice.baatcheet.story.entity.StoryDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StoryDetailsRepository extends JpaRepository<StoryDetails,Integer> {
    List<StoryDetails> findByStory(Story storyId);
}
