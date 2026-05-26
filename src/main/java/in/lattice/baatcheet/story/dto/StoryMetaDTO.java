package in.lattice.baatcheet.story.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class StoryMetaDTO {
    private int storyId;
    private String storyTitle;
    private String storyDesc;
    @NotNull(message = "Story type can't be null")
    private List<Integer> storyType;
    private List<TagDTO> tags;
    private List<TriggerDTO> triggers;
    private String keywords;

    @NotNull(message = "Language can't be null")
    private int originalLanguage;

    private String speechBubbleColor;
    private String storyBackgroundCardUri;

    private int authorId;
    private String authorName;
    private String authorAvatar;
    private String authorGenderAbv;
    private String authorLocationAbv;
    private Integer authorAge;
    private String country;
    private String state;
    private String city;
    private Integer readTime;
    private int status;
    private Boolean saved;
}
