package in.lattice.baatcheet.story.dto.admin;

import lombok.*;

import java.util.List;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AdminStoryDetailsDTO {
    @Getter
    @Setter
    private int storyDetailsId;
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
    private List<AdminSectionDTO> sections;

}
