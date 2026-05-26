package in.lattice.baatcheet.user.entity;


import in.lattice.baatcheet.user.enums.FeedbackSectionEnum;
import in.lattice.baatcheet.user.enums.FeedbackTypeEnum;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Data
@Builder
@Table(name = "users_feedback")
@Entity
@AllArgsConstructor
@RequiredArgsConstructor
public class UsersFeedback {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int feedbackId;

    @Column(name = "feedback_section")
    private FeedbackSectionEnum feedbackSection;

    @Column(name = "feedback_type")
    private FeedbackTypeEnum feedbackType;

    @Column(name = "comments", columnDefinition = "VARCHAR(5000)")
    private String comments;

    @Column(name = "userId")
    private Integer userId;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;


}
