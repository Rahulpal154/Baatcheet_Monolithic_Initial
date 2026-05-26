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
public class NoteDTO {
    private int noteId;
    private int userId  ;
    private String answerText;
    private List<MediaLinksDTO> mediaLink;
    private String placeHolderText;
    private LocalDateTime updatedOn;
    private List<PromptDTO> prompts;
    private List<QuestionMasterDTO> questionMasterDTOList;
}
