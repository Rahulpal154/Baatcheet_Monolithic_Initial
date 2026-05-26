package in.lattice.baatcheet.story.dto.filter;

import in.lattice.baatcheet.story.enums.StoryType;
import lombok.*;

import java.time.ZonedDateTime;
import java.util.List;
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class StoryViewDTO {
    @Getter
    @Setter
    private Integer storyId;
    @Getter
    @Setter
    private String title;
    @Getter
    @Setter
    private String storyDescription;
    @Getter
    @Setter
    private String speechBubbleColor;
    @Getter
    @Setter
    private String storyBackgroundCardUri;
    @Getter
    @Setter
    private Integer tagId;
    @Getter
    @Setter
    private Integer triggerId;
    @Getter
    @Setter
    private Integer authorId;
    @Getter
    @Setter
    private String authorName;
    @Getter
    @Setter
    private Short authorAge;
    @Getter
    @Setter
    private String authorAvatar;
    @Getter
    @Setter
    private Byte authorGenderId;
    @Getter
    @Setter
    private String authorGenderName;
    @Getter
    @Setter
    private Integer authorCityId;
    @Getter
    @Setter
    private String authorCityName;
    @Getter
    @Setter
    private Integer authorStateId;
    @Getter
    @Setter
    private Integer authorCountryId;
    @Getter
    @Setter
    private List<Integer> authorCommunityIds;
    @Getter
    @Setter
    private String authorCommunity;
    @Getter
    @Setter
    private List<StoryType> storyType;
    @Getter
    @Setter
    private Integer readTime;
    @Getter
    @Setter
    private Boolean isSaved;
    @Getter
    @Setter
    private List<Integer> reactionType;
    @Getter
    @Setter
    private ZonedDateTime updatedOn;
}
