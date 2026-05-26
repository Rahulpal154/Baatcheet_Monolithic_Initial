package in.lattice.baatcheet.user.dto;


import in.lattice.baatcheet.user.dto.admin.CommunityAdminDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserDTO {
    private int userId;
    private String userName;
    private int userAge;
    private String email;
    private String userAvatar;
    private long userMobile;
    private int languageEnum;
    private Integer userGenderId;
    private int locationId;
    private String locationName;
    private List<TagDTO> tags;
    private List<TriggerDTO> triggers;
    private List<CommunityAdminDTO> userCommunity;
    private boolean isEmailLogin;
}
