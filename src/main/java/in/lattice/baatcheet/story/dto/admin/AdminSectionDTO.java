package in.lattice.baatcheet.story.dto.admin;


import in.lattice.baatcheet.story.enums.ReactionType;
import lombok.*;

import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AdminSectionDTO {
    @Getter
    @Setter
    private int sectionId;
    @Getter
    @Setter
    private int sectionType;
    @Getter
    @Setter
    private String sectionContent;
    @Getter
    @Setter
    private int sectionOrderNo;
    @Getter
    @Setter
    private Map<ReactionType,Long> sectionReactionCount;
}
