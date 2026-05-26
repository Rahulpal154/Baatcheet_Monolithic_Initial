package in.lattice.baatcheet.author.repository;


import in.lattice.baatcheet.author.entity.Author;
import in.lattice.baatcheet.author.entity.Community;
import in.lattice.baatcheet.user.entity.CommunityUserMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
public interface CommunityRepository extends JpaRepository<Community, Integer> {

    List<Community> findByAuthor(Author author);
}
