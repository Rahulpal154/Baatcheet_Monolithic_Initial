package in.lattice.baatcheet.story.dto.search;
import lombok.*;

import java.util.List;
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaginatedStoryResultDTO {
    @Getter
    @Setter
    private List<StoryListDTO> searchResult;
    @Getter
    @Setter
    private boolean pagination;
    @Getter
    @Setter
    private int pageIndex;
}