package in.lattice.baatcheet.user.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "submission_prompts")
public class SubmissionPrompts {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "sp_id")
    private int spId;
    @ManyToOne
    @JoinColumn(name = "submission_id")
    private UserSubmission userSubmission;
    @ManyToOne
    @JoinColumn(name = "question_id")
    private QuestionMaster questionMaster;
    @Column(name = "question_text")
    private String questionText;
    @Column(name = "question_order")
    private int questionOrder;
    @Column(name = "answer_text", length = 5000)
    private String answerText;
    @Column(name = "created_on")
    private LocalDateTime createdOn;
    @Column(name = "updated_on")
    private LocalDateTime updatedOn;
    @Column(name = "media_link")
    private String mediaLink;
}
