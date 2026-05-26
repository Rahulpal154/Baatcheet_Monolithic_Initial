package in.lattice.baatcheet.story.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@Builder
@Table(name = "story_trigger_map")
@AllArgsConstructor
@NoArgsConstructor
public class StoryTrigger {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int ut_id;

    @Column(name = "trigger_id")
    private int triggerId;

    @ManyToOne
    @JoinColumn(name = "story_id")
    private Story story;
}
