package in.lattice.baatcheet.user.dto.accountDTO;


import in.lattice.baatcheet.user.dto.StoryUserDTO;
import in.lattice.baatcheet.user.dto.noteDTO.StoryReflectionDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountDTO {
    private int storyRead;
    private int storyReflected;
    private int reactCount;
    private List<StoryUserDTO> recentlyViewed;
    private List<StoryReflectionDTO> reflectedStories;
    private int preferredLanguage;
}