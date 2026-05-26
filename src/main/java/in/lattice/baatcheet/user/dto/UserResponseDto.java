package in.lattice.baatcheet.user.dto;


import in.lattice.baatcheet.user.entity.CommunityUserMapping;
import in.lattice.baatcheet.user.entity.TagsUserMap;
import in.lattice.baatcheet.user.entity.TriggersUserMap;
import in.lattice.baatcheet.user.entity.UserSubmission;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserResponseDto {

    private int userId;
    private String userName;
    private int userAge;
    private long userMobile;
    private int userGenderId;
    private int languageEnum;
    private int locationId;
    private String locationName;
    private String userEmail;
    private String userAvatar;
    private List<TriggersUserMap> triggers;
    private List<TagsUserMap> userTag;
    private List<CommunityUserMapping> userCommunity;
    private List<UserSubmission> userSubmissions;
    private String jwtToken;
    private boolean isEmailLogin;
}
