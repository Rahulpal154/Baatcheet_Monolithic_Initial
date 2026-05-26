package in.lattice.baatcheet.user.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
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
@Table(name = "user_tag_map")
public class TagsUserMap {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        @Column(name = "ut_id")
        private int utId;

        @Column(name = "tag_id")
        private int tagId;

        @Column(name = "tag_name")
        private String tagName;

        @JsonIgnore
        @ManyToOne
        @JoinColumn(name = "user_id")
        private UserEntity userEntity;

    }
