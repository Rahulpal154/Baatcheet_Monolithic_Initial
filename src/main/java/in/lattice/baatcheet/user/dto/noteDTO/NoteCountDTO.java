package in.lattice.baatcheet.user.dto.noteDTO;
import lombok.Builder;
import lombok.Data;

import java.sql.Timestamp;
@Data
@Builder
public class NoteCountDTO {
    private Integer noteCount;
    private Timestamp updatedOn;
}
