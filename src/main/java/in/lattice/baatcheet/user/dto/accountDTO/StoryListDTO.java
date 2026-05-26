package in.lattice.baatcheet.user.dto.accountDTO;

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
public class StoryListDTO {
    private int storyId;
    private String storyTitle;
    private Timestamp createdOn;
    private Timestamp updatedOn;
    private int readTime;
    private int storyStatus;
    private List<String> languages;
    private List<TagDTO> tags;
}
