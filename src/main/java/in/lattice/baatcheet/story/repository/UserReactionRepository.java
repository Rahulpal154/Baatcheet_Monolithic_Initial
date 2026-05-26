package in.lattice.baatcheet.story.repository;

import in.lattice.baatcheet.story.entity.Section;
import in.lattice.baatcheet.story.entity.UserReaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface UserReactionRepository extends JpaRepository<UserReaction,Integer> {

    List<UserReaction> findAllBySection_SectionId(int sectionId);

    @Query("SELECT ur FROM UserReaction ur JOIN ur.section s WHERE ur.userId = :userId AND s.sectionId = :sectionId")
    UserReaction findUserReactionByUserIdAndSectionId(@Param("userId") int userId, @Param("sectionId") int sectionId);

    @Modifying
    @Transactional
    @Query("DELETE FROM UserReaction ur WHERE ur.userId = :userId AND ur.section = :section")
    void deleteByUserIdAndSection(@Param("userId") int userId, @Param("section") Section section);


}
