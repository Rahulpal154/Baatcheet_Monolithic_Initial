package in.lattice.baatcheet.story.dto;


import in.lattice.baatcheet.story.enums.SectionType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SectionUpload {
    private int sectionId;
    private SectionType sectionType;
    private String sectionContent;
    private int sectionOrderNo;
    private short isDeleted;

}
