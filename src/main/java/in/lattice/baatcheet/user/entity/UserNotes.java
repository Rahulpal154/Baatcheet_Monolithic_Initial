package in.lattice.baatcheet.user.entity;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "user_notes")
public class UserNotes {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "note_id")
    private int noteId;

    @Column(name = "user_id")
    private int userId;

    @Column(name = "draft_text", length = 5000)
    private String draftText;

    @Column(name = "media_link")
    private String mediaLink;

    @Column(name = "draft_text_hi", length = 5000)
    private String draftTextHi;

    @Column(name = "media_link_hi")
    private String mediaLinkHi;

    @Column(name = "created_on")
    private LocalDateTime createdOn;

    @Column(name = "updated_on")
    private LocalDateTime updatedOn;

    @OneToMany(mappedBy = "userNotes", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<NotePrompts> notePrompts;
}

