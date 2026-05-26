package in.lattice.baatcheet.misc.dto;

import lombok.*;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TriggerListDTO {
    @Getter
    @Setter
    private int triggerId;
    @Getter
    @Setter
    private String triggerName;
    @Getter
    @Setter
    private String triggerNameHi;
    @Getter
    @Setter
    private int storyCount;
    @Getter
    @Setter
    private List<StoryResponse> stories;
}
