package in.lattice.baatcheet.user.dto;


import in.lattice.baatcheet.user.enums.CommunityEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CommunityDTO {
    private CommunityEnum communityId;
}
