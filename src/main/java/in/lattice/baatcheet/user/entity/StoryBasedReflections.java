package in.lattice.baatcheet.user.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Timestamp;
import java.util.List;
@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "story_reflections")
public class StoryBasedReflections {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "reflection_id")
    private int reflectionId;
    @Column(name = "story_id")
    private int storyId;
    @ManyToOne
    @JoinColumn(name = "user_id")
    private UserEntity userEntity;
    @ManyToOne
    @JoinColumn(name = "question_id")
    private QuestionMaster questionMaster;
    @Column(name = "answer_text", length = 5000)
    private String answerText;
    @Column(name = "reflection_count")
    private int reflectionCount;
    @Column(name = "updated_on")
    private Timestamp updatedOn;
    @Column(name = "media_link")
    private String mediaLink;
    @OneToMany(mappedBy = "storyBasedReflections", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<QuestionOption> questionOptions;
}
