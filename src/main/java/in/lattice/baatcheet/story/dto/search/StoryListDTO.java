package in.lattice.baatcheet.story.dto.search;


import in.lattice.baatcheet.story.dto.TagDTO;
import in.lattice.baatcheet.story.dto.TriggerDTO;
import in.lattice.baatcheet.story.enums.StoryType;
import lombok.*;

import java.util.List;
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StoryListDTO {
    @Getter
    @Setter
    private int storyId;
    @Getter
    @Setter
    private String storyTitle;
    @Getter
    @Setter
    private List<StoryType> storyType;//
    @Getter
    @Setter
    private List<TagDTO> tags;
    @Getter
    @Setter
    private List<TriggerDTO> triggers;//
    @Getter
    @Setter
    private String keywords;//
    @Getter
    @Setter
    private int originalLanguage;
    @Getter
    @Setter
    private String speechBubbleColor;
    @Getter
    @Setter
    private String storyBackgroundCardUri;
    @Getter
    @Setter
    private int authorId;
    @Getter
    @Setter
    private String authorName;
    @Getter
    @Setter
    private String storyDesc;
    @Getter
    @Setter
    private String authorAvatar;
    @Getter
    @Setter
    private String authorGenderAbv;
    @Getter
    @Setter
    private Integer authorAge;
    @Getter
    @Setter
    private String country;
    @Getter
    @Setter
    private String state;
    @Getter
    @Setter
    private String city;
    @Getter
    @Setter
    private Integer readTime;
    @Getter
    @Setter
    private int status;
    @Getter
    @Setter
    private Boolean saved;
    @Getter
    @Setter
    private Double score;
}