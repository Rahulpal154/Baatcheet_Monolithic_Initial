package in.lattice.baatcheet.user.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class CommunityDataDto {
    private int communityId;
    private String communityName;
}