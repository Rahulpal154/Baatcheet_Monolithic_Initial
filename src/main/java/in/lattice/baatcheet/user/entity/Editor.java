package in.lattice.baatcheet.user.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;


@Table(name = "editor_master")
@Entity
@Getter
@Setter
@ToString
@RequiredArgsConstructor
public class Editor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "editor_id", unique = true)
    private int editorId;

    @Column(name = "editor_full_name", nullable = false)
    private String editorName;

    @Column(name = "editor_email", nullable = false)
    private String editorEmail;

    @Column(name = "is_active", nullable = false)
    private boolean isActive;

    @Column(name = "is_admin", nullable = false)
    private boolean isAdmin;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

}
