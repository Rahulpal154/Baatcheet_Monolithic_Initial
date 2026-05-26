package in.lattice.baatcheet.user.dto;


import in.lattice.baatcheet.author.enums.AuthorType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AuthorDTO {
    private int authorId;
    private int userId;
    private String authorName;
    private String authorAvatar;
    private Integer authorGenderId;
    private String authorGenderName;
    private String authorGenderAbv;
    private short authorAge;
    private int authorCountryId;
    private int authorStateId;
    private int authorCityId;
    private String authorCityName;
    private String authorStateName;
    private String authorCountryName;
    private String email;
    private Long userMobile;
    private AuthorType authorsType;
    private int locationId;
    private String locationName;
    private List<CommunityDTO> authorCommunity;
    private LocalDateTime createdOn;
    private LocalDateTime updatedOn;
    private Integer visitorId;
}
