package in.lattice.baatcheet.user.repository;

import in.lattice.baatcheet.user.entity.Editor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EditorRepository extends JpaRepository<Editor, Integer> {


}
