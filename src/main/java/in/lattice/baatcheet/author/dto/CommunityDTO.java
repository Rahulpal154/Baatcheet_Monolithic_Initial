package in.lattice.baatcheet.author.dto;

import lombok.*;
@Data
@Builder
@AllArgsConstructor
public class CommunityDTO {
    @Getter
    @Setter
    private int communityId;
    @Getter
    @Setter
    private String communityName;
}
