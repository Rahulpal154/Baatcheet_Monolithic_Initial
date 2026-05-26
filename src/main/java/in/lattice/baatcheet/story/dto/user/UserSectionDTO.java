package in.lattice.baatcheet.story.dto.user;


import in.lattice.baatcheet.story.enums.ReactionType;
import lombok.*;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserSectionDTO {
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
    private ReactionType reactionType;
}
