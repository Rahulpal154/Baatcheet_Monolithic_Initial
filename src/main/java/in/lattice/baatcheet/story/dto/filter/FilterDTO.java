package in.lattice.baatcheet.story.dto.filter;

import lombok.*;

import java.util.List;
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FilterDTO {
    @Getter
    @Setter
    private List<FilterStoryDTO> searchResult;
    @Getter
    @Setter
    private boolean pagination;
    @Getter
    @Setter
    private int pageIndex;
}
