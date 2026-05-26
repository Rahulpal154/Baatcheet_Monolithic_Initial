package in.lattice.baatcheet.story.dto;


import in.lattice.baatcheet.story.enums.RegionalLanguage;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StoryDetailUpload {

    private int storyDetailsId;
    private RegionalLanguage language;
    private String regionalTitle;
    private String regionalDesc;
    private String audioLink;
    private List<SectionUpload> sections;

}
