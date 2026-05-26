package in.lattice.baatcheet.user.entity;


import in.lattice.baatcheet.user.enums.QuestionModuleEnum;
import in.lattice.baatcheet.user.enums.QuestionTypeEnum;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "note_prompts")
public class NotePrompts {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "prompt_id")
    private int promptId;

    @ManyToOne
    @JoinColumn(name = "note_id")
    private UserNotes userNotes;

    @ManyToOne
    @JoinColumn(name = "question_id", nullable = true)
    private QuestionMaster questionMaster;

    @Column(name = "question_text")
    private String questionText;

    @Column(name = "question_order")
    private int questionOrder;

    @Column(name = "answer_text", length = 5000)
    private String answerText;

    @Column(name = "media_link")
    private String mediaLink;

    @Column(name = "created_on")
    private LocalDateTime createdOn;

    @Column(name = "updated_on")
    private LocalDateTime updatedOn;

    @Column(name = "question_module")
    private QuestionModuleEnum questionModule;

    @Column(name = "question_type")
    private QuestionTypeEnum questionType;
}

