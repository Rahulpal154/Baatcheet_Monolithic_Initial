package in.lattice.baatcheet.story.dto.filter;

import lombok.*;
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TagFilterDTO {
    @Getter
    @Setter
    private Integer tagId;
    @Getter
    @Setter
    private String tagName;
}
