package in.lattice.baatcheet.user.dto.accountDTO;


import in.lattice.baatcheet.user.dto.admin.CommunityDataDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AuthorDetailDTO {
    private String userName;
    private String userAvatar;
    private int userAge;
    private String email;
    private long userMobile;
    private int userGenderId;
    private String userGenderName;
    private String state;
    private Integer stateId;
    private String city;
    private Integer cityId;
    private List<StoryListDTO> stories;
    private List<CommunityDataDto> authorCommunity;
}
