package in.lattice.baatcheet.misc.dto;

import lombok.*;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StoryDTO {
    @Getter
    @Setter
    private int storyId;
    @Getter
    @Setter
    private String storyTitle;
    @Getter
    @Setter
    private List<TagsDTO> tags;
    @Getter
    @Setter
    private List<TriggersDTO> triggers;
}
