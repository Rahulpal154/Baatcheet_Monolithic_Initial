package in.lattice.baatcheet.user.service.impl;

import in.lattice.baatcheet.user.dto.request.UsersFeedbackDto;
import in.lattice.baatcheet.user.dto.response.UsersFeedbackResponseDto;
import in.lattice.baatcheet.user.entity.UsersFeedback;
import in.lattice.baatcheet.exception.UserNotFoundException;
import in.lattice.baatcheet.user.repository.UserRepository;
import in.lattice.baatcheet.user.repository.UsersFeedbackRepository;
import in.lattice.baatcheet.user.service.UsersFeedbackService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class UsersFeedbackServiceImpl implements UsersFeedbackService {

    private final UserRepository userRepository;
    private final UsersFeedbackRepository usersFeedbackRepository;
    public UsersFeedbackServiceImpl(UsersFeedbackRepository usersFeedbackRepository, UserRepository userRepository){
        this.usersFeedbackRepository = usersFeedbackRepository;
        this.userRepository = userRepository;
    }

    @Override
    public ResponseEntity<UsersFeedbackDto> createFeedback(UsersFeedback usersFeedbackDto) {
        if(usersFeedbackDto.getUserId() != null) {
            userRepository.findById(usersFeedbackDto.getUserId()).orElseThrow(() -> new UserNotFoundException("User doesn't exist"));
        }
        usersFeedbackDto.setCreatedAt(LocalDateTime.now());
        UsersFeedback savedUserFeedback = usersFeedbackRepository.save(usersFeedbackDto);
        UsersFeedbackDto requestDto = new UsersFeedbackDto();
        requestDto.setFeedbackId(savedUserFeedback.getFeedbackId());
        requestDto.setFeedbackType(savedUserFeedback.getFeedbackType().ordinal());
        requestDto.setFeedbackSection(savedUserFeedback.getFeedbackSection().ordinal());
        requestDto.setUserId(savedUserFeedback.getUserId() != null ? savedUserFeedback.getUserId() : null);
        requestDto.setComments(savedUserFeedback.getComments());
        requestDto.setCreatedAt(savedUserFeedback.getCreatedAt());
        return ResponseEntity.ok().body(requestDto);
    }

    @Override
    public ResponseEntity<List<UsersFeedbackResponseDto>> getAllUsersFeedbackList(int pageLimit, int offset, String searchKeyword) {

        Pageable pageable = PageRequest.of(offset, pageLimit, Sort.by("created_at"));
        Page<Object[]> usersFeedbackList = usersFeedbackRepository.searchFeedbackByKeyWord(searchKeyword, pageable);
        List<UsersFeedbackResponseDto> feedbackResponseList = usersFeedbackList.getContent().stream()
                .map(userFeedback -> UsersFeedbackResponseDto.builder()
                        .userId((Integer) userFeedback[0])
                        .userName((String) userFeedback[1])
                        .feedbackSection((Byte) userFeedback[2])
                        .feedbackType((Byte) userFeedback[3])
                        .comments((String) userFeedback[4])
                        .createdAt(userFeedback[5] != null ? ((Timestamp) userFeedback[5]).toLocalDateTime(): null)
                        .build())
                .toList();
        return ResponseEntity.ok().body(feedbackResponseList);
    }

    @Override
    public ResponseEntity<List<UsersFeedbackResponseDto>> getFeedbackByUserIdList(int userId, int pageLimit, int offset, String searchKeyword) {
        Pageable pageable = PageRequest.of(offset, pageLimit, Sort.by("created_at"));
        Page<Object[]> usersFeedbackList = usersFeedbackRepository.searchFeedbackByUserIdandKeyWord(searchKeyword, userId, pageable);
        List<UsersFeedbackResponseDto> feedbackResponseList = usersFeedbackList.getContent().stream()
                .map(userFeedback -> UsersFeedbackResponseDto.builder()
                        .userId((Integer) userFeedback[0])
                        .userName((String) userFeedback[1])
                        .feedbackSection((Byte) userFeedback[2])
                        .feedbackType((Byte) userFeedback[3])
                        .comments((String) userFeedback[4])
                        .createdAt(userFeedback[5] != null ? ((Timestamp) userFeedback[5]).toLocalDateTime(): null)
                        .build())
                .toList();
        return ResponseEntity.ok().body(feedbackResponseList);
    }
    @Override
    public ResponseEntity<List<UsersFeedbackResponseDto>> allUsersFeedbackList() {
        List<Object[]> usersFeedbackList = usersFeedbackRepository.getAllFeedbackSortedByCreatedAt();
        List<UsersFeedbackResponseDto> feedbackResponseList = usersFeedbackList.stream()
                .map(userFeedback -> UsersFeedbackResponseDto.builder()
                        .userId(userFeedback[0] != null ? (Integer)userFeedback[0] : null)
                        .userName(userFeedback[1] != null ? (String) userFeedback[1] : null)
                        .feedbackSection((Byte) userFeedback[2])
                        .feedbackType((Byte) userFeedback[3])
                        .comments((String) userFeedback[4])
                        .createdAt(userFeedback[5] != null ? ((Timestamp) userFeedback[5]).toLocalDateTime(): null)
                        .build())
                .toList();
        return ResponseEntity.ok().body(feedbackResponseList);
    }

    @Override
    public ResponseEntity<List<UsersFeedbackResponseDto>> feedbackByUserIdList(int userId) {
        List<Object[]> usersFeedbackList = usersFeedbackRepository.getAllFeedbackByUserIdSortedByCreatedAt(userId);
        List<UsersFeedbackResponseDto> feedbackResponseList = usersFeedbackList.stream()
                .map(userFeedback -> UsersFeedbackResponseDto.builder()
                        .userId((Integer) userFeedback[0])
                        .userName((String) userFeedback[1])
                        .feedbackSection((Byte) userFeedback[2])
                        .feedbackType((Byte) userFeedback[3])
                        .comments((String) userFeedback[4])
                        .createdAt(userFeedback[5] != null ? ((Timestamp) userFeedback[5]).toLocalDateTime(): null)
                        .build())
                .toList();
        return ResponseEntity.ok().body(feedbackResponseList);
    }


}
