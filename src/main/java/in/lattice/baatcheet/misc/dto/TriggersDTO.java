package in.lattice.baatcheet.misc.dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;
@Data
public class TriggersDTO {
    @Getter
    @Setter
    private Integer triggerId;
    @Getter
    @Setter
    private String triggerName;
    @Getter
    @Setter
    private String triggerNameHi;
}
