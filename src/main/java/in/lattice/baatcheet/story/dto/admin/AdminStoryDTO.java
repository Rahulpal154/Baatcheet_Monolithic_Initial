package in.lattice.baatcheet.story.dto.admin;


import in.lattice.baatcheet.story.dto.TagDTO;
import in.lattice.baatcheet.story.dto.TriggerDTO;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AdminStoryDTO {
    @Getter
    @Setter
    private int storyId;
    @Getter
    @Setter
    private String storyTitle;
    @Getter
    @Setter
    private List<AdminStoryDetailsDTO> storyDetails;
    @Getter
    @Setter
    private int authorId;
    @Getter
    @Setter
    private String authorName;
    @Getter
    @Setter
    private String authorAvatar;
    @Getter
    @Setter
    private String authorGenderName;
    @Getter
    @Setter
    private int authorAge;
    @Getter
    @Setter
    private String authorCityName;
    @Getter
    @Setter
    private String authorStateName;
    @Getter
    @Setter
    private String authorCountryName;
    @Getter
    @Setter
    private int originalLanguage;
    @Getter
    @Setter
    private String displayStoryType;
    @Getter
    @Setter
    private List<Integer> storyType;
    @Getter
    @Setter
    private LocalDateTime firstPublishedOn;
    @Getter
    @Setter
    private LocalDateTime lastEditedOn;
    @Getter
    @Setter
    private LocalDateTime createdOn;
    @Getter
    @Setter
    private int readTime;
    @Getter
    @Setter
    private int storyStatus;
    @Getter
    @Setter
    private String speechBubbleColor;
    @Getter
    @Setter
    private String storyBackgroundCardUri;
    @Getter
    @Setter
    private List<TagDTO> tags;
    @Getter
    @Setter
    private List<TriggerDTO> triggers;
    @Getter
    @Setter
    private String keywords;
    @Getter
    @Setter
    private Integer storyReactions;
    @Getter
    @Setter
    private Integer userAnsweredQuestion;
    @Getter
    @Setter
    private Integer storyBasedReflections;
    @Getter
    @Setter
    private Integer bookmarked;

}
