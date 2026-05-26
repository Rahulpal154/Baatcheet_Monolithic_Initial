package in.lattice.baatcheet.user.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UsersFeedbackResponseDto {

        private Integer userId;
        private String userName;
        private byte feedbackSection;
        private byte feedbackType;
        private String comments;
        private LocalDateTime createdAt;

}