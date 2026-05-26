package in.lattice.baatcheet.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TriggerDTO {
    private int triggerId;
    private String triggerName;
}
