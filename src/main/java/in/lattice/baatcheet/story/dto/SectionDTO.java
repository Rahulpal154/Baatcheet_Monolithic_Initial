package in.lattice.baatcheet.story.dto;


import in.lattice.baatcheet.story.enums.ReactionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SectionDTO {
    private int sectionId;
    private int sectionType;
    private String sectionContent;
    private int sectionOrderNo;
    private ReactionType reactionType;
    private int storyDetailsId;
    private int storyId;
    private String authorName;
    private String authorAvatar;
    private String storyBackgroundCardUri;
}
