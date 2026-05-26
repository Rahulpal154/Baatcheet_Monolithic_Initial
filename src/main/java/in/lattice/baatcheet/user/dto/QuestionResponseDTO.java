package in.lattice.baatcheet.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuestionResponseDTO {
    private Integer questionId;
    private Integer questionModule;
    private String questionText;
    private Integer questionType;
    private List<QuestionOptionDTO> optionsList;
}
