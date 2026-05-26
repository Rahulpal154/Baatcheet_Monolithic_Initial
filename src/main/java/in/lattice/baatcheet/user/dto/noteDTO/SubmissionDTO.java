package in.lattice.baatcheet.user.dto.noteDTO;
import lombok.Builder;
import lombok.Data;

import java.sql.Timestamp;
@Data
@Builder
public class SubmissionDTO {
    private Integer submissionId;
    private String submissionTitle;
    private Timestamp submittedOn;
}
