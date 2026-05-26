package in.lattice.baatcheet.user.dto.noteDTO;
import in.lattice.baatcheet.user.dto.TagDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Timestamp;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StoryReflectionDTO {
    private Integer storyId;
    private String storyTitle;
    private Integer reflectionCount;
    private Timestamp updatedOn;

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
