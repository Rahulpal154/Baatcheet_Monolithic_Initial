package in.lattice.baatcheet.story.dto;


import in.lattice.baatcheet.common.GenderEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuthorDTO {

    private int authorId;
    private String authorName;
    private String authorNameHi;
    private String authorAvatar;
    private GenderEnum authorGenderId;
    private String authorGenderName;
    private String authorGenderAbv;
    private Integer authorAge;
    private String authorCountryName;
    private String authorStateName;
    private String authorCityName;
    private String authorLocationAbv;
    private List<CommunityDTO> authorCommunity;
}
