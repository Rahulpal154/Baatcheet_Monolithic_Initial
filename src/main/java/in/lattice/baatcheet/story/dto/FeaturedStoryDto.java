package in.lattice.baatcheet.story.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FeaturedStoryDto {

    private int storyId;
    private int featuredSequence;
    private String storyTitle;
    private int authorId;
    private int authorAge;
    private String authorName;
    private int authorGender;
    private String authorCountry;
    private String authorState;
    private String authorCity;
    private int readTime;


}
