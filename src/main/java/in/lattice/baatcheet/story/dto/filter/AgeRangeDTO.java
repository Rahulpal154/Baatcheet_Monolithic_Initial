package in.lattice.baatcheet.story.dto.filter;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
@Data
public class AgeRangeDTO {
    @Getter
    @Setter
    private Integer minAge;
    @Getter
    @Setter
    private Integer maxAge;
}
