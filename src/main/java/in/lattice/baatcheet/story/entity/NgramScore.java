package in.lattice.baatcheet.story.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "tfidf_scores")
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class NgramScore {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name = "term")
    private String term;
    @Column(name = "score")
    private Double score;
    @Column(name = "field_type")
    private String fieldType;
    @Column(name = "story_id")
    private Integer storyId;
}
