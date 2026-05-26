package in.lattice.baatcheet.user.entity.account;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Timestamp;
@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "user_story_interaction")
public class UserStoryInteraction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_story_interaction_id")
    private int usId;
    @Column(name = "user_id")
    private int userId;
    @Column(name = "story_id")
    private int storyId;
    @Column(name = "updated_on", columnDefinition = "TIMESTAMP DEFAULT '2023-11-01 00:00:00'")
    private Timestamp updatedOn;
    @Column(name = "visitor_id", columnDefinition = "VARCHAR(36)")
    private String visitorId;
    @Column(name = "mark_as_read", columnDefinition = "boolean default false")
    private boolean markAsRead;
}
