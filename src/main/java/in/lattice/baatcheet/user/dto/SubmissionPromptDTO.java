package in.lattice.baatcheet.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SubmissionPromptDTO {
    private int spId;
    private int submissionId;
    private int questionId;
    private String questionText;
    private int questionOrder;
    private String answerText;
    private String placeholderText;
    private LocalDateTime createdOn;
    private LocalDateTime updatedOn;
    private List<MediaLinksDTO> mediaLink;
}
