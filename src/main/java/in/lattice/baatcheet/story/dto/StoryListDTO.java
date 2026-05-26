package in.lattice.baatcheet.story.dto;


import in.lattice.baatcheet.story.enums.StoryStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StoryListDTO {

    private int storyId;
    private String storyTitle;
    private StoryStatus storyStatus;
    private int authorId;
    private String authorName;
    private List<TagDTO> tags;
    private List<String> languages;
    private LocalDateTime firstPublishedOn;
    private LocalDateTime lastEditedOn;
    private int readTime;
    private int featuredSequence;
    private Integer authorAge;
    private String authorGenderAbv;
    private String authorCityName;

}
