package in.lattice.baatcheet.story.dto.user;


import in.lattice.baatcheet.story.dto.TagDTO;
import in.lattice.baatcheet.story.dto.TriggerDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserStoryDTO {
    private int storyId;
    private String storyTitle;
    private List<UserStoryDetailsDTO> storyDetails;
    private int authorId;
    private String authorName;
    private String authorAvatar;
    private String authorGenderAbv;
    private int authorAge;
    private String authorLocationAbv;
    private int originalLanguage;
    private List<Integer> storyType;
    private String displayStoryType;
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
    private Boolean bookmarked;


}
