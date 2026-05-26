package in.lattice.baatcheet.story.dto;



import in.lattice.baatcheet.common.GenderEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StoryCardDTO {

    private int storyId;
    private String storyTitle;
    private String storyDesc;
    private List<TagDTO> tags;
    private List<TriggerDTO> triggers;
    private String storyBackgroundCardUri;
    private String speechBubbleColor;
    private int authorId;
    private String authorName;
    private String authorAvatar;
    private int age;
    private GenderEnum gender;
    private String authorGenderAbv;
    private String country;
    private String state;
    private String city;
    private Integer readTime;
    private int score;
    private Boolean saved;
}
