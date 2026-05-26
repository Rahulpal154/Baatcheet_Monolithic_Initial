package in.lattice.baatcheet.user.dto;


import in.lattice.baatcheet.user.enums.SubmissionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SubmissionAdminDTO {
    private int submissionId;
    private Integer userId;
    private String storyTitle;
    private String storyDescription;
    private String storyImage;
    private AuthorDTO author;
    private SubmissionStatus status;
    private LocalDateTime createdOn;
    private LocalDateTime updatedOn;
}
