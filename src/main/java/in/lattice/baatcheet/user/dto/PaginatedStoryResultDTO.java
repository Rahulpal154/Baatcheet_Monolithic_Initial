package in.lattice.baatcheet.user.dto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaginatedStoryResultDTO {
    private List<StoryListDTO> searchResult;
    private boolean pagination;
    private int pageIndex;
}