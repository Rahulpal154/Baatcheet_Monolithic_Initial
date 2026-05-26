package in.lattice.baatcheet.user.dto.admin;


import in.lattice.baatcheet.common.GenderEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserListDTO {
    private int userId;
    private String email;
    private long mobile;
    private String name;
    private int readStory;
    private int storySubmitted;
    private int age;
    private GenderEnum gender;
    private List<CommunityDataDto> userCommunity;
    private String city;
    private String state;
    private int authorStateId;
    private int authorCityId;
    private Boolean authorType;
    private Boolean isParticipant;
}
