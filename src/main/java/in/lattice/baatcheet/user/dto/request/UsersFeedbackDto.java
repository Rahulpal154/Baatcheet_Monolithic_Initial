package in.lattice.baatcheet.user.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UsersFeedbackDto {

    private int feedbackId;
    private Integer userId;
    private int feedbackSection;
    private int feedbackType;
    private String comments;
    private LocalDateTime createdAt;

}
