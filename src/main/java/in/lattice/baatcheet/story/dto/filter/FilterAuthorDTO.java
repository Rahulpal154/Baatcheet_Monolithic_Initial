package in.lattice.baatcheet.story.dto.filter;
import lombok.*;

import java.util.List;
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FilterAuthorDTO {
    @Getter
    @Setter
    private int authorId;
    @Getter
    @Setter
    private String authorName;
    @Getter
    @Setter
    private String authorAvatar;
    @Getter
    @Setter
    private Short authorAge;
    @Getter
    @Setter
    private Integer authorGenderId;
    @Getter
    @Setter
    private String authorGenderName;
    @Getter
    @Setter
    private Integer authorCityId;
    @Getter
    @Setter
    private String authorCityName;
    @Getter
    @Setter
    private Integer authorStateId;
    @Getter
    @Setter
    private Integer authorCountryId;
    @Getter
    @Setter
    private List<CommunityAdminDTO> authorCommunity;
}
