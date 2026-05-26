package in.lattice.baatcheet.story.dto.user;

import lombok.*;

import java.util.List;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserStoryDetailsDTO {
    @Getter
    @Setter
    private int language;
    @Getter
    @Setter
    private String regionalTitle;
    @Getter
    @Setter
    private String regionalDesc;
    @Getter
    @Setter
    private String audioLink;
    @Getter
    @Setter
    private List<UserSectionDTO> sections;

}
