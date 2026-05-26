package in.lattice.baatcheet.misc.dto;

import lombok.*;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MergeDTO {
    @Getter
    @Setter
    private List<Integer> tagsToMerge;
    @Getter
    @Setter
    private List<Integer> triggersToMerge;
    @Getter
    @Setter
    private String newTagName;
    @Getter
    @Setter
    private String newTagNameHi;
    @Getter
    @Setter
    private String newTriggerName;
    @Getter
    @Setter
    private String newTriggerNameHi;
}
