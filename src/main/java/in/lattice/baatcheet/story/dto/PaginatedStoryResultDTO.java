package in.lattice.baatcheet.story.dto;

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
    private List<StoryCardDTO> searchResult;
    private boolean pagination;
    private int pageIndex;
}