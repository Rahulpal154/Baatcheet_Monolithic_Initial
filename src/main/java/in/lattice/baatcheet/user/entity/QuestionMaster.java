package in.lattice.baatcheet.user.entity;


import in.lattice.baatcheet.user.enums.QuestionModuleEnum;
import in.lattice.baatcheet.user.enums.QuestionTypeEnum;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "question_master")
public class QuestionMaster {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "question_id")
    private int questionId;
    @Column(name = "question_text",length = 300)
    private String questionTextEn;
    @Column(name = "question_text_hi",length = 300)
    private String questionTextHi;
    @Column(name = "question_type")
    private QuestionTypeEnum questionType;
    @Column(name = "question_module")
    private QuestionModuleEnum questionModule;
    @Column(name = "placeholder_text_en", length = 1000)
    private String placeholderTextEn;

    @Column(name = "placeholder_text_hi", length = 1000)
    private String placeholderTextHi;

}

