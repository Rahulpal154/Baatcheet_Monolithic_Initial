package in.lattice.baatcheet.misc.dto;

import lombok.*;
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class StoryResponse {
    @Getter
    @Setter
    private int storyId;
    @Getter
    @Setter
    private String storyTitle;
}
