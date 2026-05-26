package in.lattice.baatcheet.story.entity;

import in.lattice.baatcheet.story.enums.RegionalLanguage;
import in.lattice.baatcheet.story.enums.StoryStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.List;


@Entity
@Table(name = "story_master")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Story {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int storyId;


    @Column(name = "title")
    private String storyTitle;

    @Column(name = "story_desc")
    private String storyDesc;

    @Column(name = "story_background_card_uri")
    private String storyBackgroundCardUri;

    @Column(name = "author_id")
    private int authorId;

    @Column(name = "author_name", nullable = false)
    private String authorName;

    @Column(name = "story_type")
    @OneToMany(mappedBy = "story")
    private List<StoryTypeMap> storyType;

    @Column(name = "original_language")
    private RegionalLanguage originalLanguage;

    private List<String> languages;

    private String keywords;

    @Column(name = "story_status")
    @NotNull(message = "Story status can't be null")
    private StoryStatus status;

    @Column(name = "speech_bubble_color")
    private String speechBubbleColor;

    @Column(name = "read_time")
    private int readTime;

    @Column(name = "first_published_on")
    private LocalDateTime firstPublishedOn;

    @Column(name = "featured_sequence")
    private int featuredSequence;

    @Column(name = "created_on")
    @CreationTimestamp
    private LocalDateTime createdOn;

    @Column(name = "is_saved")
    private boolean isSaved;

    @Column(name = "is_published")
    private Boolean isPublished;

    @Column(name = "updated_on")
    private LocalDateTime updatedOn;

    @OneToMany(mappedBy = "story")
    private List<StoryDetails> storyDetails;

    @OneToMany(mappedBy = "story")
    private List<StoryTag> tags;

    @OneToMany(mappedBy = "story")
    private List<StoryTrigger> triggers;

    @Transient
    private int storyMatchScore;

}
