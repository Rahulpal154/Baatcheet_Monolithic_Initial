package in.lattice.baatcheet.story.dto.filter;
import lombok.*;

import java.util.List;
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FilterPayloadDTO {
    @Getter
    @Setter
    private List<Integer> tags;
    @Getter
    @Setter
    private List<Integer> triggers;
    @Getter
    @Setter
    private List<AgeRangeDTO> authorAge;
    @Getter
    @Setter
    private List<Integer> storyType;
    @Getter
    @Setter
    private List<Integer> gender;
    @Getter
    @Setter
    private Integer reactionType;
    @Getter
    @Setter
    private List<Integer> community;
    @Getter
    @Setter
    private String sortType;
}
