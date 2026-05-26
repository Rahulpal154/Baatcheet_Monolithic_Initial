package in.lattice.baatcheet.user.dto.accountDTO;


import in.lattice.baatcheet.user.dto.admin.CommunityDataDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AdminUserDetailDTO {
    private String userName;
    private int userAge;
    private String userEmail;
    private long userMobile;
    private int userGenderId;
    private String userGenderName;
    private List<CommunityDataDto> userCommunity;
    private Integer locationId;
    private String locationName;
    private String state;
    private Integer stateId;
    private String city;
    private Integer cityId;
    private int storyRead;
    private int questionnairesResponse;
    private int totalReactionCount;
    private int hopefulReactionCount;
    private int inspiringReactionCount;
    private int helpfulReactionCount;
    private int relatableReactionCount;
    private int emotionalReactionCount;
    private int storiesReflectedOn;
    private String reflectionStarted;
    private int storySubmitted;
    private int publishStoryCount;
    private List<StoryTypeCardDTO> publishedStories;
    private List<StoryTypeCardDTO> submittedStories;
    private Boolean isParticipant;
}
