package in.lattice.baatcheet.user.dto.admin;

import in.lattice.baatcheet.user.dto.TagDTO;
import in.lattice.baatcheet.user.dto.TriggerDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AdminStoryDTO {
    private int storyId;
    private String storyTitle;
    private List<AdminStoryDetailsDTO> storyDetails;
    private int authorId;
    private String authorName;
    private String authorAvatar;
    private String authorGenderName;
    private int authorAge;
    private String authorStateName;
    private String authorCountryName;
    private int originalLanguage;
    private List<Integer> storyType;
    private LocalDateTime firstPublishedOn;
    private LocalDateTime lastEditedOn;
    private LocalDateTime createdOn;
    private int readTime;
    private int storyStatus;
    private String speechBubbleColor;
    private String storyBackgroundCardUri;
    private List<TagDTO> tags;
    private List<TriggerDTO> triggers;
    private String keywords;
    private int storyReactions;
    private int userAnsweredQuestion;
    private int storyBasedReflections;
    private Boolean bookmarked;

}
