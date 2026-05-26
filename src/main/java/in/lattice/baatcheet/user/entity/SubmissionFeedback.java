package in.lattice.baatcheet.user.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "submission_feedback")
public class SubmissionFeedback {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "feedback_id")
    private int feedbackId;
    @ManyToOne(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "submission_id")
    private UserSubmission userSubmission;
    @ManyToOne(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "question_id")
    private QuestionMaster questions;
    @Column(name = "answer_text", length = 5000)
    private String answerText;
    @Column(name = "media_link")
    private String mediaLink;
    @Column(name = "created_on", columnDefinition = "TIMESTAMP DEFAULT '2023-11-01 00:00:00'")
    private LocalDateTime createdOn;
    @Column(name = "updated_on", columnDefinition = "TIMESTAMP DEFAULT '2023-11-01 00:00:00'")
    private LocalDateTime updatedOn;
}
