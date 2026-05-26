package in.lattice.baatcheet.author.entity;


import in.lattice.baatcheet.author.enums.AuthorType;
import in.lattice.baatcheet.common.GenderEnum;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Data
@Builder
@Table(name = "authors")
@Entity
@AllArgsConstructor
@RequiredArgsConstructor
public class Author {
    @Id
    @Column(name = "author_id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int authorId;
    @Column(name = "author_name")
    private String authorName;

    @Column(name = "author_name_hi")
    private String authorNameHi;

    @Column(name = "author_avatar")
    private String authorAvatar;

    @Column(name = "author_gender_id")
    @NotNull(message = "Gender id can't be null")
    private GenderEnum authorGenderId;

    @Column(name = "author_gender_name")
    private String authorGenderName;

    @Column(name = "author_age")
    private short authorAge;

    @Column(name = "author_country_id")
    private Integer authorCountryId;

    @Column(name = "author_state_id")
    private Integer authorStateId;

    @Column(name = "author_city_id")
    private Integer authorCityId;

    @Column(name = "author_city_name")
    private String authorCityName;

    @Column(name = "author_email")
    private String email;

    @Column(name = "author_mobile")
    private Long userMobile;

    @OneToMany(mappedBy = "author", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<Community> authorCommunity;

    @Column(name = "location_id")
    private Integer locationId;
    @Column(name = "location_name")
    private String locationName;
    @Column(name = "author_type", columnDefinition = "tinyint DEFAULT 0")
    private AuthorType authorType;

    @Column(name = "users_id")
    private Integer usersId;
  
    @Column(name = "created_on", columnDefinition = "TIMESTAMP DEFAULT '2023-11-01 00:00:00'")
    private LocalDateTime createdOn;

    @Column(name = "updated_on", columnDefinition = "TIMESTAMP DEFAULT '2023-11-01 00:00:00'")
    private LocalDateTime updatedOn;
    @Column(name = "visitor_id")
    private Integer visitorId;
}
