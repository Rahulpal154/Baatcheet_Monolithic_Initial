package in.lattice.baatcheet.story.dto.filter;

import lombok.*;
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TriggerFilterDTO {
    @Getter
    @Setter
    private Integer triggerId;
    @Getter
    @Setter
    private String triggerName;
}
