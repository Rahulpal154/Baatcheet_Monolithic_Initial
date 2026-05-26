package in.lattice.baatcheet.user.repository;
import in.lattice.baatcheet.user.entity.NotePrompts;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
public interface NotePromptsRepository extends JpaRepository<NotePrompts, Integer> {
    @Modifying
    @Transactional
    @Query(value = "DELETE FROM note_prompts WHERE prompt_id =?", nativeQuery = true)
    void deleteByPromptId(int promptId);
}
