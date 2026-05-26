package in.lattice.baatcheet.user.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.extern.jackson.Jacksonized;

@Getter
@Builder
@Jacksonized
public class UserLoginRequestDto {

    private String userEmail;
    private Long userMobile;
}
