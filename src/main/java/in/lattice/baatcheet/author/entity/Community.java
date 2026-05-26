package in.lattice.baatcheet.author.entity;

import in.lattice.baatcheet.author.enums.CommunityEnum;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@RequiredArgsConstructor
@Entity
@Builder
@AllArgsConstructor
@Table(name = "author_community_map")
public class Community {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ac_id")
    private int acId;

    @Column(name = "community_id")
    private CommunityEnum communityId;

    @Column(name = "community_name")
    private String communityName;

    @ManyToOne
    @JoinColumn(name = "author_id")
    private Author author;

}
