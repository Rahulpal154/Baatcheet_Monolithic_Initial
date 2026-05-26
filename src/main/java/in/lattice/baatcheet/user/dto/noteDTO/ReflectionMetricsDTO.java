package in.lattice.baatcheet.user.dto.noteDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReflectionMetricsDTO {
    private NoteCountDTO notes;
    private List<SubmissionDTO> submissions;
    private List<StoryReflectionDTO> storyReflections;
}
