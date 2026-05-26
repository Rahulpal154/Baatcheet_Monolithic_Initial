package in.lattice.baatcheet.visitor.entity;
import in.lattice.baatcheet.user.enums.LanguageEnum;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.ToString;
@Table(name = "visitor_master")
@Entity
@Getter
@Setter
@ToString
@RequiredArgsConstructor
public class Visitor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", unique = true)
    private int id;
    @Column(name = "visitor_id")
    private String visitorId;
    @Column(name = "preferred_language")
    private LanguageEnum languageEnum;
}
