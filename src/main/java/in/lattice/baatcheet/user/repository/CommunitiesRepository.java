package in.lattice.baatcheet.user.repository;
import in.lattice.baatcheet.user.entity.CommunityUserMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
public interface CommunitiesRepository extends JpaRepository<CommunityUserMapping, Integer> {
    @Modifying
    @Transactional
    @Query(value = "DELETE FROM user_community_map WHERE user_id = ?", nativeQuery = true)
    void deleteCommunityByUserId(int id);
    @Query(value = "SELECT * FROM user_community_map WHERE user_id = ? LIMIT 1", nativeQuery = true)
    Optional<CommunityUserMapping> findByUserId(int id);
}