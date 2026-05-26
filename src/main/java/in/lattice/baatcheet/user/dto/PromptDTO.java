package in.lattice.baatcheet.user.dto;


import in.lattice.baatcheet.user.enums.QuestionModuleEnum;
import in.lattice.baatcheet.user.enums.QuestionTypeEnum;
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
public class PromptDTO {
    private int promptId;
    private int noteId;
    private int userId;
    private int questionId; // -1 for custom questions
    private String questionText;
    private int questionOrder;
    private String answerText;
    private String placeholderText;
    private List<MediaLinksDTO> mediaLink;
    private LocalDateTime createdOn;
    private LocalDateTime updatedOn;
    private QuestionModuleEnum questionModule;
    private QuestionTypeEnum questionType;
}
