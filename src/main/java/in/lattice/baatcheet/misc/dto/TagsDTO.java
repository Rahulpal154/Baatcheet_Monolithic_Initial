package in.lattice.baatcheet.misc.dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;
@Data
public class TagsDTO {
    @Getter
    @Setter
    private Integer tagId;
    @Getter
    @Setter
    private String tagName;
    @Getter
    @Setter
    private String tagNameHi;
}
