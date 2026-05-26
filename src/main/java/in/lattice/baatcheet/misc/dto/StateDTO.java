package in.lattice.baatcheet.misc.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class StateDTO {
    @Getter
    @Setter
    private int stateId;
    @Getter
    @Setter
    private String stateName;
    @Getter
    @Setter
    private int countryId;
}
