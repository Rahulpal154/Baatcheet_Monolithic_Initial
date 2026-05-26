package in.lattice.baatcheet.story.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;

import in.lattice.baatcheet.story.enums.RegionalLanguage;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@Table(name = "story_details")
@AllArgsConstructor
@NoArgsConstructor
@Data
public class StoryDetails{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "story_details_id")
    private int storyDetailsId;

    @Column(name = "language")
    private RegionalLanguage language;

    @Column(name = "regional_title")
    private String regionalTitle;

    @Column(name = "regional_desc")
    private String regionalDesc;

    @Column(name = "audio_link")
    private String audioLink;

    @OneToMany(mappedBy = "storyDetails")
    private List<Section> sections;

    @ManyToOne
    @JoinColumn(name = "story_id")
    @JsonIgnore
    private Story story;
}
