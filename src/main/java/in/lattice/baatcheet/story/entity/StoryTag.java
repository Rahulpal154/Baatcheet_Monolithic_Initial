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
@Table(name = "story_tag_map")
@AllArgsConstructor
@NoArgsConstructor
public class StoryTag {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int ut_id;

    @Column(name = "tag_id")
    private int tagId;

    @ManyToOne
    @JoinColumn(name = "story_id")
    private Story story;
}
