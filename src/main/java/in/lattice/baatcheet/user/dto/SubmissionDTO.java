package in.lattice.baatcheet.user.dto;


import in.lattice.baatcheet.user.enums.SubmissionStatus;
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
public class SubmissionDTO {
    private Integer submissionId;
    private Integer userId;
    private String storyTitle;
    private String storyDescription;
    private String storyImage;
    private String answerText;
    private List<MediaLinksDTO> mediaLink;
    private AuthorDTO author;
    private SubmissionStatus status;
    private LocalDateTime createdOn;
    private LocalDateTime updatedOn;
    private List<SubmissionPromptDTO> submissionPrompts;
    private List<QuestionMasterDTO> questionMasterList;
    private Boolean emailLogin;
    private Integer storyType;
    private Integer visitorId;
}
