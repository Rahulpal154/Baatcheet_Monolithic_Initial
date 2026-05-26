package in.lattice.baatcheet.misc.dto;

import lombok.*;
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LocationDTO {
    @Getter
    @Setter
    private int locationId;
    @Getter
    @Setter
    private String locationName;
    @Getter
    @Setter
    private int locationType;
    @Getter
    @Setter
    private int parentId;
}
