package in.lattice.baatcheet.story.dto;


import in.lattice.baatcheet.common.GenderEnum;
import in.lattice.baatcheet.story.dto.filter.TagListDTO;
import in.lattice.baatcheet.story.dto.filter.TriggerListDTO;
import in.lattice.baatcheet.story.enums.AgeGroup;
import in.lattice.baatcheet.story.enums.CommunityEnum;
import in.lattice.baatcheet.story.enums.StoryType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class HomeStoryList {

    private List<TagListDTO> tags;
    private List<TriggerListDTO> triggers;
    private List<StoryType> storyType;
    private List<AgeGroup> ageGroups;
    private List<GenderEnum> gender;
    private List<CommunityEnum> community;
    private PaginatedStoryResultDTO storyBasedOnProfile;
    private List<StoryCardDTO> storyFeatured;
    private List<StoryCardDTO> recentlyViewed;

}
