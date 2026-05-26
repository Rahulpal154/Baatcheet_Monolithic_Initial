package in.lattice.baatcheet.user.dto.admin;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AdminStoryDetailsDTO {
    private int storyDetailsId;
    private int language;
    private String regionalTitle;
    private String regionalDesc;
    private String audioLink;
}
