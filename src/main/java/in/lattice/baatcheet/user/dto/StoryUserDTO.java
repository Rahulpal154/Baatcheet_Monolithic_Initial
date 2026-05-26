package in.lattice.baatcheet.user.dto;

import lombok.Data;

import java.util.List;

@Data
public class StoryUserDTO {
    private int storyId;
    private String storyTitle;
    private String keywords;
    private String authorName;
    private String authorAvatar;
    private Integer authorGenderName;
    private Short authorAge;
    private Integer authorCountryId;
    private int readTime;
    private String authorLocationName;
    private List<TagDTO> tags;
}
