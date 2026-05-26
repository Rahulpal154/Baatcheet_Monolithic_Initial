package in.lattice.baatcheet.misc.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "trigger_master",uniqueConstraints = @UniqueConstraint(columnNames = "trigger_desc"))
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Triggers {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer triggerId;

    @Column(name = "trigger_desc", nullable = false)
    private String triggerName;

    @Column(name = "trigger_desc_hi")
    private String triggerNameHi;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "created_on")
    @CreationTimestamp
    private LocalDateTime createdOn;

    @Column(name = "updated_on")
    @UpdateTimestamp
    private LocalDateTime updatedOn;

}
