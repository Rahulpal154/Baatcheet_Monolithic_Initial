package in.lattice.baatcheet.misc.entity;


import in.lattice.baatcheet.misc.enums.Type;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "location_master")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Location {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "location_id")
    private int locationId;

    @Column(name = "location")
    private String locationName;

    @Column(name = "type")
    private Type type;

    @Column(name = "shortname")
    private String shortName;

    @Column(name = "parent_id")
    private int parentId;

}
