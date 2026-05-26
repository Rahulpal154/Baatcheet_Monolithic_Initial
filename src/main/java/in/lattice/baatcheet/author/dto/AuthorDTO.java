package in.lattice.baatcheet.author.dto;


import in.lattice.baatcheet.author.enums.AuthorType;
import lombok.*;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AuthorDTO {
    @Getter
    @Setter
    private int authorId;
    @Getter
    @Setter
    private String authorName;
    @Getter
    @Setter
    private String authorNameHi;
    @Getter
    @Setter
    private String authorAvatar;
    @Getter
    @Setter
    private int authorGenderId;
    @Getter
    @Setter
    private String authorGenderName;
    @Getter
    @Setter
    private String authorGenderAbv;
    @Getter
    @Setter
    private short authorAge;
    @Getter
    @Setter
    private Integer authorCountryId;
    @Getter
    @Setter
    private Integer authorStateId;
    @Getter
    @Setter
    private Integer authorCityId;
    @Getter
    @Setter
    private String authorCityName;
    @Getter
    @Setter
    private String authorStateName;
    @Getter
    @Setter
    private String authorCountryName;
    @Getter
    @Setter
    private String authorLocationAbv;
    @Getter
    @Setter
    private Integer userId;
    @Getter
    @Setter
    private List<CommunityDTO> authorCommunity;
    @Getter
    @Setter
    private AuthorType authorType;
}
