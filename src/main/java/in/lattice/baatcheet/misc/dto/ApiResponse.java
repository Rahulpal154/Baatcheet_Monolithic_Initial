package in.lattice.baatcheet.misc.dto;

import lombok.*;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ApiResponse {
    @Getter
    @Setter
    private String message;
    @Getter
    @Setter
    private String filePath;
}
