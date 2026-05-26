package in.lattice.baatcheet.user.service;

import in.lattice.baatcheet.user.dto.ExistingUserDTO;
import in.lattice.baatcheet.user.dto.UserDTO;
import in.lattice.baatcheet.user.dto.UserLoginRequestDto;
import in.lattice.baatcheet.user.dto.UserResponseDto;
import in.lattice.baatcheet.user.entity.UserEntity;
import in.lattice.baatcheet.user.enums.LanguageEnum;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.Transactional;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.List;
import java.util.Map;

public interface UserService {
    UserResponseDto saveUser(UserEntity userEntity);
    List<UserDTO> getAllUsers() throws Exception;
    UserDTO getUserById(Integer userId) throws Exception;
    UserEntity updateUser(UserEntity userEntity, int id, String token) throws Exception;
    boolean deleteUser(int userId) throws Exception;
    ExistingUserDTO checkExistingUser(UserLoginRequestDto requestDto, HttpServletResponse response) throws Exception;
    @Transactional
    ResponseEntity<Map<String, String>> updateLanguage(int userId, LanguageEnum newLanguage);
    ResponseEntity<Map<String, String>> updateUserParticipantStatus(int userId, boolean isParticipant);

    boolean resetUserInteraction(int userId);
    boolean clearReflectionAndNotes(int userId);
    ResponseEntity<byte[]> downloadAllUserData();
    UserEntity loadUserByUsername(String username) throws UsernameNotFoundException;
}
