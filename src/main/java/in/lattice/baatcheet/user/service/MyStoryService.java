package in.lattice.baatcheet.user.service;
import in.lattice.baatcheet.common.MyStoryDto;
import org.springframework.http.ResponseEntity;
public interface MyStoryService {
    ResponseEntity<Object> createStory(String token, MyStoryDto storyDto, Integer visitorId);
    ResponseEntity<Object> updateStory(String token, Integer submissionId, MyStoryDto storyDto);
}
