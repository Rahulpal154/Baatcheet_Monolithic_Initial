package in.lattice.baatcheet.story.dto.filter;
import lombok.*;
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TagListDTO {
    @Getter
    @Setter
    private int storyCount;
    @Getter
    @Setter
    private int tagId;
    @Getter
    @Setter
    private String tagDesc;
}
