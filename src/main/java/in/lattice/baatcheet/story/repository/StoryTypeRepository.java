package in.lattice.baatcheet.story.repository;

import in.lattice.baatcheet.story.entity.StoryTypeMap;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StoryTypeRepository extends JpaRepository<StoryTypeMap,Integer> {
}
