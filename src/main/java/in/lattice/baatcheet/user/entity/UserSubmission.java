package in.lattice.baatcheet.user.entity;


import com.fasterxml.jackson.annotation.JsonIgnore;
import in.lattice.baatcheet.author.entity.Author;
import in.lattice.baatcheet.user.enums.StoryType;
import in.lattice.baatcheet.user.enums.SubmissionStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "user_submission")
public class UserSubmission {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "submission_id")
    private int submissionId;
    @ManyToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = true)
    @JsonIgnore
    private UserEntity userEntity;
    @Column(name = "story_title")
    private String storyTitle;
    @Column(name = "story_description", columnDefinition = "TEXT")
    private String storyDescription;
    @Column(name = "draft_text", length = 5000)
    private String draftText;
    @Column(name = "media_link", columnDefinition = "TEXT")
    private String mediaLink;
    @Column(name = "draft_text_hi", length = 5000)
    private String draftTextHi;
    @Column(name = "media_link_hi", columnDefinition = "TEXT")
    private String mediaLinkHi;
    @Column(name = "story_img")
    private String storyImage;
    @ManyToOne(cascade= CascadeType.MERGE, fetch = FetchType.EAGER)
    @JoinColumn(name = "author_id")
    private Author author;
    @Column(name = "story_status")
    private SubmissionStatus status;
    @Column(name = "is_copied")
    private Boolean isCopied;
    @Column(name = "created_on")
    private LocalDateTime createdOn;
    @Column(name = "updated_on")
    private LocalDateTime updatedOn;
    @OneToMany(mappedBy = "userSubmission", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<SubmissionPrompts> submissionPrompts;
    @Column(name = "story_type")
    private StoryType storyType;
    @Column(name = "visitor_id")
    private Integer visitorId;
}
