package in.lattice.baatcheet.misc.dto;

import lombok.*;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TagListDTO {
    @Getter
    @Setter
    private int tagId;
    @Getter
    @Setter
    private String tagName;
    @Getter
    @Setter
    private String tagNameHi;
    @Getter
    @Setter
    private int storyCount;
    @Getter
    @Setter
    private List<StoryResponse> stories;
}
