package in.lattice.baatcheet.misc.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class CountryDTO {
    @Getter
    @Setter
    private int countryId;
    @Getter
    @Setter
    private String countryName;
    @Getter
    @Setter
    private String shortName;
}
