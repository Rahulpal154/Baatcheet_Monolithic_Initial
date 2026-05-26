package in.lattice.baatcheet.story.dto;


import in.lattice.baatcheet.common.GenderEnum;
import in.lattice.baatcheet.story.enums.RegionalLanguage;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserDTO {
    private int userId;
    private int userAge;
    private GenderEnum userGenderId;
    private RegionalLanguage languageEnum;
    private List<TagDTO> tags;
    private List<TriggerDTO> triggers;
    private String userStateName;
    private String userCityName;
    private List<CommunityDTO> userCommunity;

}
