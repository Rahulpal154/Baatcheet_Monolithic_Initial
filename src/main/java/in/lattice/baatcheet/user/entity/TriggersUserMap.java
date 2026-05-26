package in.lattice.baatcheet.user.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

@EqualsAndHashCode(exclude = {"userEntity"})
@Data
@RequiredArgsConstructor
@Entity
@Builder
@AllArgsConstructor
@Table(name = "user_trigger_map")
public class TriggersUserMap {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "utrigger_id")
    private int utId;

    @Column(name = "trigger_id")
    private int triggerId;

    @Column(name = "trigger_name")
    private String triggerName;

    @JsonBackReference
    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "user_id")
    private UserEntity userEntity;

    @Column(name = "visitor_id", columnDefinition = "VARCHAR(36)")
    private String visitorId;

}
