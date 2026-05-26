package in.lattice.baatcheet.misc.dto;

import lombok.*;
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CityDTO {
    @Getter
    @Setter
    private int cityId;
    @Getter
    @Setter
    private String cityName;
    @Getter
    @Setter
    private int stateId;
}
