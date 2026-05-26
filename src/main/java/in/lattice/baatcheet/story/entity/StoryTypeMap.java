package in.lattice.baatcheet.story.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;

import in.lattice.baatcheet.story.enums.StoryType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "story_type_map")
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class StoryTypeMap {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int st_id;

    @Column(name = "story_type")
    private StoryType storyType;

    @ManyToOne
    @JoinColumn(name = "story_id")
    private Story story;

}
