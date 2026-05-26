package in.lattice.baatcheet.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FeedbackDTO {
    private int feedbackId;
    private int submissionId;
    private Integer userId;
    private int questionId;
    private String questionText;
    private String answerText;
    private List<MediaLinksDTO> mediaLink;
    private LocalDateTime createdOn;
    private LocalDateTime updatedOn;
}
