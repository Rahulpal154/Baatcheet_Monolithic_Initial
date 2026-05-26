package in.lattice.baatcheet.user.dto;


import in.lattice.baatcheet.user.entity.QuestionOption;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Timestamp;
import java.util.List;
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReflectionDTO {
    private int reflectionId;
    private int storyId;
    private int userId;
    private Integer questionId;
    private int questionType;
    private String questionText;
    private String answerText;
    private String storyTitle;
    private int reflectionCount;
    private Timestamp updatedOn;
    private List<MediaLinksDTO> mediaLink;
    private List<QuestionOption> questionOptions;
}
