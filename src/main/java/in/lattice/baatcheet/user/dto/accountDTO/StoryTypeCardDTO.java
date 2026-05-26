package in.lattice.baatcheet.user.dto.accountDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StoryTypeCardDTO {
    private Integer id;
    private String storyTitle;
    private String storyDesc;
    private LocalDateTime createdOn;
    private LocalDateTime updatedOn;
    private String storyStatus;
}
