package in.lattice.baatcheet.story.dto;


import in.lattice.baatcheet.story.enums.ReactionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserReactionDTO {
    private int reactionId;
    private int userId;
    private ReactionType reactionType;
    private int sectionId;

}
