package in.lattice.baatcheet.common;
import in.lattice.baatcheet.user.dto.MediaLinksDTO;
import in.lattice.baatcheet.user.enums.StoryType;
import lombok.*;

import java.util.List;
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MyStoryDto {
    private String storyTitle;
    private String storyDescription;
    private String storyImage;
    private String authorName;
    private int locationId;
    private String locationName;
    private int genderId;
    private String authorAvatar;
    private Long mobile;
    private short age;
    private String email;
    private int storyType;
    private List<MediaLinksDTO> mediaLink;
    private List<MediaLinksDTO> mediaLinkHi;
    private Integer storyStatus;
}
