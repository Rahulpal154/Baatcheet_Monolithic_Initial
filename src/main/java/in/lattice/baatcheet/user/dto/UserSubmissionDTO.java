package in.lattice.baatcheet.user.dto;


import in.lattice.baatcheet.author.entity.Author;
import in.lattice.baatcheet.user.entity.SubmissionPrompts;
import in.lattice.baatcheet.user.enums.SubmissionStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Timestamp;
import java.util.List;
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserSubmissionDTO {
    private int submissionId;
    private int userId;
    private String storyTitle;
    private String storyDescription;
    private String storyImage;
    private Author author;
    private SubmissionStatus status;
    private Timestamp createdOn;
    private Timestamp updatedOn;
    private List<SubmissionPrompts> submissionPrompts;
}
