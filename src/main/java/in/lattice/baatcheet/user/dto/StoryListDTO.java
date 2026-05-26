package in.lattice.baatcheet.user.dto;


import in.lattice.baatcheet.user.enums.StoryType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StoryListDTO {
    private int storyId;
    private String storyTitle;
    private List<StoryType> storyType;
    private List<TagDTO> tags;
    private List<TriggerDTO> triggers;
    private String keywords;
    private int originalLanguage;
    private String speechBubbleColor;
    private String storyBackgroundCardUri;
    private int authorId;
    private String authorName;
    private String storyDesc;
    private String authorAvatar;
    private String authorGenderAbv;
    private Integer authorAge;
    private String country;
    private String state;
    private String city;
    private Integer readTime;
    private int status;
    private Boolean saved;
}