package in.lattice.baatcheet.user.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExistingUserDTO {
    private String userExists;
    private int userId;
    private String jwtToken;
    private boolean isEmailLogin;
}
