package in.lattice.baatcheet.story.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;

import in.lattice.baatcheet.story.enums.SectionType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@Table(name = "section_master")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Section {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "section_id")
    private int sectionId;

    @Column(name = "section_type")
    private SectionType sectionType;

    @Column(name = "section_content",columnDefinition = "TEXT")
    private String sectionContent;

    @Column(name = "section_order_no")
    private int sectionOrderNo;

    @ManyToOne
    @JsonIgnore
    @JoinColumn(name = "story_details_id")
    private StoryDetails storyDetails;

    @OneToMany(mappedBy = "section")
    private List<UserReaction> userReactions;


}
