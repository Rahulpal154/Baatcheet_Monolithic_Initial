package in.lattice.baatcheet.story.dto.filter;

import lombok.*;

import java.time.ZonedDateTime;
import java.util.List;
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FilterStoryDTO {
    @Getter
    @Setter
    private int storyId;
    @Getter
    @Setter
    private String storyTitle;
    @Getter
    @Setter
    private String storyDesc;
    @Getter
    @Setter
    private List<TagFilterDTO> tags;
    @Getter
    @Setter
    private List<TriggerFilterDTO> triggers;
    @Getter
    @Setter
    private String speechBubbleColor;
    @Getter
    @Setter
    private String storyBackgroundCardUri;
    @Getter
    @Setter
    private FilterAuthorDTO author;
    @Getter
    @Setter
    private int authorId;
    @Getter
    @Setter
    private List<Integer> storyType;
    @Getter
    @Setter
    private int readTime;
    @Getter
    @Setter
    private ZonedDateTime updatedOn;
    @Getter
    @Setter
    private int score;
    @Getter
    @Setter
    private List<Integer> reactionType;
    @Getter
    @Setter
    private Boolean saved;
    @Getter
    @Setter
    private String authorGenderAbv;
    @Getter
    @Setter
    private String country;
    @Getter
    @Setter
    private String state;
}
