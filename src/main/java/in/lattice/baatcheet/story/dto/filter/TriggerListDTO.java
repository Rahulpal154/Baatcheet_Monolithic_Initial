package in.lattice.baatcheet.story.dto.filter;
import lombok.*;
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
    private String triggerStatus;
}
