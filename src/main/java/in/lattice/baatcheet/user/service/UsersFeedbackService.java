package in.lattice.baatcheet.user.service;

import in.lattice.baatcheet.user.dto.request.UsersFeedbackDto;
import in.lattice.baatcheet.user.dto.response.UsersFeedbackResponseDto;
import in.lattice.baatcheet.user.entity.UsersFeedback;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface UsersFeedbackService {

    ResponseEntity<UsersFeedbackDto> createFeedback(UsersFeedback usersFeedbackDto);
    ResponseEntity<List<UsersFeedbackResponseDto>> getAllUsersFeedbackList(int pageLimit, int offset, String searchKeyword);
    ResponseEntity<List<UsersFeedbackResponseDto>> getFeedbackByUserIdList(int userId, int pageLimit, int offset, String searchKeyword);

    //https://github.com/LatticeInnovations/baatcheet-main/issues/752
    ResponseEntity<List<UsersFeedbackResponseDto>> allUsersFeedbackList();
    ResponseEntity<List<UsersFeedbackResponseDto>> feedbackByUserIdList(int userId);

}
