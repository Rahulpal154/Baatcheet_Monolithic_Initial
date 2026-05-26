package in.lattice.baatcheet.user.dto;
import lombok.Builder;
import lombok.Data;
@Data
@Builder
public class QuestionMasterDTO {
    private Integer questionId;
    private Integer questionModule;
    private String questionText;
    private Integer questionType;
    private String placeholderText;
}
