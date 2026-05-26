package in.lattice.baatcheet.user.entity;


import com.fasterxml.jackson.annotation.JsonIgnore;
import in.lattice.baatcheet.common.GenderEnum;
import in.lattice.baatcheet.user.enums.LanguageEnum;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.List;
@EqualsAndHashCode(exclude = {"triggers"})
@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "user_master")
public class UserEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private int userId;
    @Column(name = "user_name", nullable = false)
    private String userName;
    @Column(name = "user_age", nullable = false)
    private short userAge;
    @Column(name = "user_mobile", unique = true)
    private Long userMobile;
    @Enumerated(EnumType.STRING)
    @Column(name = "user_gender_id", nullable = false)
    private GenderEnum userGenderId;
    @Column(name = "preferred_language")
    private LanguageEnum languageEnum;
    @Column(name = "location_id", nullable = false)
    private Integer locationId;
    @Column(name = "location_name", nullable = false)
    private String locationName;
    @Column(name = "user_email", nullable = false)
    private String userEmail;
    @Column(name = "user_avatar")
    private String userAvatar;
    @Column
    @OneToMany(mappedBy = "userEntity", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<TriggersUserMap> triggers;
    @Column
    @OneToMany(mappedBy = "userEntity", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<TagsUserMap> userTag;
    @Column
    @OneToMany(mappedBy = "userEntity", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<CommunityUserMapping> userCommunity;
    @OneToMany(mappedBy = "userEntity", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    private List<UserSubmission> userSubmissions;
    @Column(name = "is_Email_Login", columnDefinition = "boolean default true")
    private boolean isEmailLogin;
    @Column(name = "is_Participant", columnDefinition = "boolean default false")
    private Boolean isParticipant;
    @Column(name = "created_on", columnDefinition = "TIMESTAMP DEFAULT '2024-01-22 00:00:01'")
    @CreationTimestamp
    private LocalDateTime createdOn;
    @Column(name = "updated_on", columnDefinition = "TIMESTAMP DEFAULT '2024-01-22 00:00:01'")
    @UpdateTimestamp
    private LocalDateTime updatedOn;
    @Override
    public String toString() {
        return "UserEntity{" +
                "userId=" + userId +
                ", userName='" + userName + '\'' +
                ", userAge=" + userAge +
                ", userMobile=" + userMobile +
                ", userGenderId=" + userGenderId +
                ", languageEnum=" + languageEnum +
                ", locationId=" + locationId +
                ", locationName='" + locationName + '\'' +
                ", userEmail='" + userEmail + '\'' +
                ", isEmailLogin=" + isEmailLogin +
                ", isParticipant=" + isParticipant +
                ", createdOn=" + createdOn +
                ", updatedOn=" + updatedOn +
                '}';
    }

}
