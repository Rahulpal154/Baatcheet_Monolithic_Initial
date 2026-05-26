package in.lattice.baatcheet.story.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;

import in.lattice.baatcheet.story.enums.ReactionType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "user_reaction_map",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id","section_id"}))
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class UserReaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "reaction_id")
    private int reactionId;

    @Column(name = "reaction_type")
    private ReactionType reactionType;

    @Column(name = "user_id")
    private int userId;

    @ManyToOne
    @JsonIgnore
    @JoinColumn(name = "section_id", referencedColumnName = "section_id")
    private Section section;
}
