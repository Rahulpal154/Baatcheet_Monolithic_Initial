package in.lattice.baatcheet.story.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SavedAndReactedDTO {
    private List<StoryCardDTO> savedStories;
    private List<SectionDTO> reactedSections;
}
