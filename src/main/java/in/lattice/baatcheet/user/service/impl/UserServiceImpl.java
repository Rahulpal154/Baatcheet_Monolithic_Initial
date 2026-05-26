package in.lattice.baatcheet.user.service.impl;

import in.lattice.baatcheet.config.CookieManager;
import in.lattice.baatcheet.config.JwtUtil;
import in.lattice.baatcheet.config.VisitorEnum;
import in.lattice.baatcheet.constants.ErrorMessage;
import in.lattice.baatcheet.exception.InvalidInputException;
import in.lattice.baatcheet.misc.entity.Tags;
import in.lattice.baatcheet.misc.entity.Triggers;
import in.lattice.baatcheet.misc.repository.TagRepository;
import in.lattice.baatcheet.misc.repository.TriggersRepository;
import in.lattice.baatcheet.user.dto.*;
import in.lattice.baatcheet.user.dto.admin.CommunityAdminDTO;
import in.lattice.baatcheet.user.dto.admin.UserListDTO;
import in.lattice.baatcheet.user.dto.noteDTO.StoryReflectionDTO;
import in.lattice.baatcheet.user.entity.*;
import in.lattice.baatcheet.user.enums.LanguageEnum;
import in.lattice.baatcheet.exception.DuplicateEntryException;
import in.lattice.baatcheet.user.repository.*;
import in.lattice.baatcheet.user.service.UserService;
import in.lattice.baatcheet.user.service.account.AuthorDetailService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.Transactional;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.*;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static in.lattice.baatcheet.constants.ErrorMessage.MESSAGE_VAR;
import static in.lattice.baatcheet.constants.ErrorMessage.USER_NOT_FOUND_ERROR;
@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final CommunitiesRepository communitiesRepository;
    private final TagsRepository tagsRepository;
    private final TagRepository tagRepository;
    private final TriggersRepository triggersRepository;
    private final TriggerRepository triggerRepository;
    private final JwtUtil jwtUtils;
    private final AuthorDetailService authorDetailService;
    private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);
    private final SavedStoryRepository savedStoryRepository;
    private final UserNotesRepository userNotesRepository;
    private final SubmissionFeedbackRepository submissionFeedbackRepository;
    private final CookieManager cookieManager;
    public UserServiceImpl(UserRepository userRepository, CommunitiesRepository communitiesRepository, TagsRepository tagsRepository, TagRepository tagRepository, TriggersRepository triggersRepository, TriggerRepository triggerRepository, JwtUtil jwtUtils, AuthorDetailService authorDetailService,
                           SavedStoryRepository savedStoryRepository,
                           UserNotesRepository userNotesRepository,
                           SubmissionFeedbackRepository submissionFeedbackRepository,
                           CookieManager cookieManager) {
        this.userRepository = userRepository;
        this.communitiesRepository = communitiesRepository;
        this.tagsRepository = tagsRepository;
        this.tagRepository = tagRepository;
        this.triggersRepository = triggersRepository;
        this.triggerRepository = triggerRepository;
        this.jwtUtils = jwtUtils;
        this.authorDetailService = authorDetailService;
        this.savedStoryRepository = savedStoryRepository;
        this.userNotesRepository = userNotesRepository;
        this.submissionFeedbackRepository = submissionFeedbackRepository;
        this.cookieManager = cookieManager;
    }
    @Override
    @Transactional
    public UserResponseDto saveUser(UserEntity userEntity) {

        validateUserEntity(userEntity);

        userEntity.setIsParticipant(false);
        UserEntity savedUser = userRepository.save(userEntity);
        String token = jwtUtils.generateToken(savedUser);

        processUserTags(savedUser);
        processUserTriggers(savedUser);
        processUserCommunities(savedUser);

        return buildUserResponseDto(savedUser, token);
    }

    private void validateUserEntity(UserEntity userEntity) {
        if (userEntity.isEmailLogin()) {
            validateEmail(userEntity);
        } else {
            validateMobile(userEntity);
        }
    }

    private void validateEmail(UserEntity userEntity) {
        if (userEntity.getUserEmail() == null) {
            throw new InvalidInputException("User Email cannot be null");
        }
        if (existsByUserEmail(userEntity.getUserEmail(), true)) {
            throw new DuplicateEntryException(ErrorMessage.EMAIL_ALREADY_EXIST_ERROR + userEntity.getUserEmail());
        }
        if(userEntity.getUserMobile() != 0 && existsByUserMobileForEmailLogin(userEntity.getUserMobile())) {
                throw new DuplicateEntryException(ErrorMessage.MOBILE_ALREADY_EXIST_ERROR + userEntity.getUserMobile());
        }
        if (existsByUserEmailForMobileLogin(userEntity.getUserEmail())) {
            throw new DuplicateEntryException(ErrorMessage.EMAIL_ALREADY_EXIST_ERROR + userEntity.getUserEmail());
        }
    }

    private void validateMobile(UserEntity userEntity) {
        if (existsByUserMobile(userEntity.getUserMobile(), false)) {
            throw new DuplicateEntryException(ErrorMessage.MOBILE_ALREADY_EXIST_ERROR + userEntity.getUserMobile());
        }
        if (existsByUserMobileForEmailLogin(userEntity.getUserMobile())) {
            throw new DuplicateEntryException(ErrorMessage.MOBILE_ALREADY_EXIST_ERROR + userEntity.getUserMobile());
        }
        if (!Objects.equals(userEntity.getUserEmail(), "") && existsByUserEmailForMobileLogin(userEntity.getUserEmail())) {
            throw new DuplicateEntryException(ErrorMessage.EMAIL_ALREADY_EXIST_ERROR + userEntity.getUserEmail());
        }
    }
    public boolean existsByUserMobile(long userMobile, boolean isEmailLogin) {
        return userRepository.countByUserMobile(userMobile, isEmailLogin) > 0;
    }
    public boolean existsByUserEmail(String userEmail, boolean isEmailLogin) {
        return userRepository.countByUserEmail(userEmail, isEmailLogin) > 0;
    }
    public boolean existsByUserMobileForEmailLogin(long userMobile) {
        return userRepository.countByUserMobileForEmailLogin(userMobile) > 0;
    }
    public boolean existsByUserEmailForMobileLogin(String userEmail) {
        return userRepository.countByUserEmailForMobileLogin(userEmail) > 0;
    }
    private void processUserTags(UserEntity userEntity) {
        if (userEntity.getUserTag() != null) {
            try {
                List<Tags> tagDTOList = getTagList(userEntity.getUserTag().stream().map(TagsUserMap::getTagId).toList());
                saveUserTags(userEntity, tagDTOList);
            } catch (Exception e) {
                throw new DuplicateEntryException("Error processing tags: " + e.getMessage());
            }
        }
    }

    private void processUserTriggers(UserEntity userEntity) {
        if (userEntity.getTriggers() != null) {
            try {
                List<Triggers> triggerDTOS = getTriggerList(userEntity.getTriggers().stream().map(TriggersUserMap::getTriggerId).toList());
                saveUserTriggers(userEntity, triggerDTOS);
            } catch (Exception e) {
                throw new DuplicateEntryException("Error processing triggers: " + e.getMessage());
            }
        }
    }

    private void processUserCommunities(UserEntity userEntity) {
        if (userEntity.getUserCommunity() != null) {
            for (CommunityUserMapping community : userEntity.getUserCommunity()) {
                community.setCommunityId(community.getCommunityId());
                community.setUserEntity(userEntity);
                communitiesRepository.save(community);
            }
        }
    }

    private UserResponseDto buildUserResponseDto(UserEntity userEntity, String token) {
        return UserResponseDto.builder()
                .userId(userEntity.getUserId())
                .userName(userEntity.getUserName())
                .userAge(userEntity.getUserAge())
                .userMobile(userEntity.getUserMobile())
                .userEmail(userEntity.getUserEmail())
                .userGenderId(userEntity.getUserGenderId().ordinal())
                .languageEnum(userEntity.getLanguageEnum().ordinal())
                .userAvatar(userEntity.getUserAvatar())
                .locationId(userEntity.getLocationId())
                .userSubmissions(userEntity.getUserSubmissions())
                .locationName(userEntity.getLocationName())
                .userCommunity(userEntity.getUserCommunity())
                .triggers(userEntity.getTriggers())
                .userTag(userEntity.getUserTag())
                .jwtToken(token)
                .isEmailLogin(userEntity.isEmailLogin())
                .build();
    }

    @Override
    public List<UserDTO> getAllUsers() throws Exception {
        List<UserEntity> users = userRepository.findAll();
        List<UserDTO> responseDTOs = new ArrayList<>();
        for (UserEntity userEntity : users) {
            UserDTO responseDTO = getUserDTO(userEntity);
            responseDTOs.add(responseDTO);
        }
        return responseDTOs;
    }
    public UserDTO getUserDTO(UserEntity userEntity) {
        UserDTO userDTO = UserDTO.builder().userId(userEntity.getUserId())
                .userName(userEntity.getUserName())
                .userAge(userEntity.getUserAge())
                .userMobile(userEntity.getUserMobile())
                .email(userEntity.getUserEmail())
                .userAvatar(userEntity.getUserAvatar())
                .languageEnum(userEntity.getLanguageEnum().ordinal())
                .userGenderId(userEntity.getUserGenderId().ordinal())
                .locationId(userEntity.getLocationId())
                .locationName(userEntity.getLocationName())
                .isEmailLogin(userEntity.isEmailLogin()).build();
        List<CommunityUserMapping> communityList = userEntity.getUserCommunity();
        List<CommunityAdminDTO> communityDTOList = new ArrayList<>();
        for (CommunityUserMapping community : communityList) {
            if (community.getCommunityId() != null) {
                CommunityAdminDTO communityDTO = CommunityAdminDTO.builder()
                        .community(community.getCommunityId().ordinal())
                        .build();
                communityDTOList.add(communityDTO);
            }
        }
        userDTO.setUserCommunity(communityDTOList);
        List<TagsUserMap> tagsUserMaps = userEntity.getUserTag();
        List<TagDTO> tagDTOList = new ArrayList<>();
        for (TagsUserMap tagsUserMap : tagsUserMaps) {
            TagDTO tagDTO = TagDTO.builder()
                    .tagId(tagsUserMap.getTagId())
                    .tagName(tagsUserMap.getTagName())
                    .build();
            tagDTOList.add(tagDTO);
        }
        userDTO.setTags(tagDTOList);
        List<TriggersUserMap> triggersUserMaps = userEntity.getTriggers();
        List<TriggerDTO> triggerDTOList = new ArrayList<>();
        for (TriggersUserMap triggersUserMap : triggersUserMaps) {
            TriggerDTO triggerDTO = TriggerDTO.builder()
                    .triggerId(triggersUserMap.getTriggerId())
                    .triggerName(triggersUserMap.getTriggerName())
                    .build();
            triggerDTOList.add(triggerDTO);
        }
        userDTO.setTriggers(triggerDTOList);
        return userDTO;
    }
    public UserEntity checkUser(Integer userId) throws Exception {
        return userRepository.findById(userId).orElseThrow(() -> new Exception(USER_NOT_FOUND_ERROR + userId));
    }
    @Override
    @Transactional
    public UserDTO getUserById(Integer userId) throws Exception {
        UserEntity userEntity = checkUser(userId);
        UserDTO userDTO = UserDTO.builder().userId(userEntity.getUserId())
                .userName(userEntity.getUserName())
                .userAge(userEntity.getUserAge())
                .userMobile(userEntity.getUserMobile())
                .email(userEntity.getUserEmail())
                .userAvatar(userEntity.getUserAvatar())
                .languageEnum(userEntity.getLanguageEnum().ordinal())
                .userGenderId(userEntity.getUserGenderId().ordinal())
                .locationId(userEntity.getLocationId())
                .locationName(userEntity.getLocationName())
                .isEmailLogin(userEntity.isEmailLogin()).build();
        List<CommunityUserMapping> communityList = userEntity.getUserCommunity();
        List<CommunityAdminDTO> communityDTOList = new ArrayList<>();
        if (communityList != null && !communityList.isEmpty()) {
            for (CommunityUserMapping community : communityList) {
                if (community.getCommunityId() != null) {
                    Integer communityOrdinal = community.getCommunityId().ordinal();
                    CommunityAdminDTO communityDTO = CommunityAdminDTO.builder()
                            .community(communityOrdinal)
                            .build();
                    communityDTOList.add(communityDTO);
                }
            }
        }
        userDTO.setUserCommunity(communityDTOList);
        List<TagsUserMap> tagsUserMaps = userEntity.getUserTag();
        List<TagDTO> tagDTOList = new ArrayList<>();
        for (TagsUserMap tagsUserMap : tagsUserMaps) {
            TagDTO tagDTO = TagDTO.builder()
                    .tagId(tagsUserMap.getTagId())
                    .tagName(userEntity.getLanguageEnum().equals(LanguageEnum.HINDI) ? tagsRepository.getTagNameInHindi(tagsUserMap.getTagId())
                            : tagsRepository.getTagNameInEnglish(tagsUserMap.getTagId()))
                    .build();
            tagDTOList.add(tagDTO);
        }
        userDTO.setTags(tagDTOList);
        List<TriggersUserMap> triggersUserMaps = userEntity.getTriggers();
        List<TriggerDTO> triggerDTOList = new ArrayList<>();
        for (TriggersUserMap triggersUserMap : triggersUserMaps) {
            TriggerDTO triggerDTO = TriggerDTO.builder()
                    .triggerId(triggersUserMap.getTriggerId())
                    .triggerName(userEntity.getLanguageEnum().equals(LanguageEnum.HINDI) ? tagsRepository.getTriggerNameInHindi(triggersUserMap.getTriggerId())
                            : tagsRepository.getTriggerNameInEnglish(triggersUserMap.getTriggerId()))
                    .build();
            triggerDTOList.add(triggerDTO);
        }
        userDTO.setTriggers(triggerDTOList);
        return userDTO;
    }
    @Override
    @Transactional
    public UserEntity updateUser(UserEntity userEntity, int id, String token) throws Exception {
        UserEntity existingUser = checkUser(id);

        // Update basic user information
        updateBasicUserInfo(existingUser, userEntity);

        // Handle community updates
        updateUserCommunities(existingUser, userEntity);

        // Handle tag updates
        updateUserTags(existingUser, userEntity, id);

        // Handle trigger updates
        updateUserTriggers(existingUser, userEntity, id);

        // Save updated user entity
        return userRepository.save(existingUser);
    }

    private void updateBasicUserInfo(UserEntity existingUser, UserEntity userEntity) {
        existingUser.setUserName(userEntity.getUserName());
        existingUser.setUserAge(userEntity.getUserAge());
        existingUser.setUserAvatar(userEntity.getUserAvatar());

        if (!existingUser.isEmailLogin()) {
            existingUser.setUserEmail(userEntity.getUserEmail());
        } else {
            existingUser.setUserMobile(userEntity.getUserMobile());
        }

        existingUser.setLanguageEnum(userEntity.getLanguageEnum());
        existingUser.setLocationId(userEntity.getLocationId());
        existingUser.setLocationName(userEntity.getLocationName());
        existingUser.setUserGenderId(userEntity.getUserGenderId());
    }
    @Transactional
    private void updateUserCommunities(UserEntity existingUser, UserEntity userEntity) {
        if (userEntity.getUserCommunity() != null) {
            communitiesRepository.deleteCommunityByUserId(existingUser.getUserId());
            existingUser.getUserCommunity().clear();
            List<CommunityUserMapping> communityDTOList = userEntity.getUserCommunity().stream()
                    .map(requestCommunity -> CommunityUserMapping.builder()
                            .communityId(requestCommunity.getCommunityId())
                            .userEntity(userEntity)
                            .build())
                    .toList();
            existingUser.getUserCommunity().addAll(communityDTOList);
        } else {
            communitiesRepository.deleteCommunityByUserId(existingUser.getUserId());
        }
    }
    @Transactional
    private void updateUserTags(UserEntity existingUser, UserEntity userEntity, int id) {
        if (userEntity.getUserTag() != null) {
            tagsRepository.deleteTagByUserId(id);

            List<Tags> tagDTOList = getTagList(userEntity.getUserTag().stream()
                    .map(TagsUserMap::getTagId)
                    .toList());

            saveUserTags(existingUser, tagDTOList);
        } else {
            tagsRepository.deleteTagByUserId(id);
        }
    }
    @Transactional
    private void updateUserTriggers(UserEntity existingUser, UserEntity userEntity, int id) {
        if (userEntity.getTriggers() != null) {
            triggerRepository.deleteTriggerByUserId(id);

            List<Triggers> triggerDTOS = getTriggerList(userEntity.getTriggers().stream()
                    .map(TriggersUserMap::getTriggerId)
                    .toList());

            saveUserTriggers(existingUser, triggerDTOS);
        } else {
            triggerRepository.deleteTriggerByUserId(id);
        }
    }

    public void deleteUserTriggers(int userId) {
        // Get the list of triggers for the user.
        List<TriggersUserMap> existingTriggers = userRepository.findTriggerByUserId(userId);
        // Delete each trigger from the trigger_user_map table.
        for (TriggersUserMap existingTrigger : existingTriggers) {
            triggerRepository.delete(existingTrigger);
        }
    }
    @Override
    public boolean deleteUser(int userId) throws Exception {
        userRepository.foreignKeyCheckDisable();
        UserEntity userEntity = checkUser(userId);
        List<TagsUserMap> tags = userEntity.getUserTag();
        tags.forEach(tagsUserMap -> tagsRepository.deleteById(tagsUserMap.getTagId()));
        List<TriggersUserMap> triggers = userEntity.getTriggers();
        triggers.forEach(triggersUserMap -> triggerRepository.deleteById(triggersUserMap.getTriggerId()));
        List<CommunityUserMapping> community = userEntity.getUserCommunity();
        community.forEach(communityUserMapping -> communitiesRepository.deleteById(communityUserMapping.getCommunityId().ordinal()));
        Optional<?> checkNotes = userRepository.checkNotes(userId);
        if(checkNotes.isPresent()){
            List<Object[]> noteIds = userRepository.noteIds(userId);
            for (Object[] noteId : noteIds){
                Integer noteID = (Integer) noteId[0];
                userRepository.deleteNotePromptByNoteId(noteID);
            }
            userRepository.deleteNotesByUserId(userId);
        }
        Optional<?> checkSubmissions = userRepository.checkSubmissions(userId);
        if(checkSubmissions.isPresent()){
            List<Object[]> submissionIds = userRepository.submissionIds(userId);
            for (Object[] submissionId : submissionIds){
                Integer submissionID = (Integer) submissionId[0];
                userRepository.deleteSubmissionPromptBySubmissionId(submissionID);
            }
            userRepository.deleteSubmissionByUserId(userId);
        }
        Optional<?> checkReaction = userRepository.checkStoriesReaction(userId);
        if (checkReaction.isPresent()) {
            userRepository.deleteStoryReaction(userId);
        }
        Optional<?> checkStoryUserInteraction = userRepository.checkStoriesUserInteraction(userId);
        if (checkStoryUserInteraction.isPresent()) {
            userRepository.deleteStoryUserInteraction(userId);
        }
        Optional<?> checkSaveStoryAndReacts = userRepository.checkSaveStoryAndReacts(userId);
        if (checkSaveStoryAndReacts.isPresent()) {
            userRepository.deleteSaveStoryAndReacts(userId);
        }
        Optional<?> checkUserFeedback = userRepository.checkUserFeedback(userId);
        if (checkUserFeedback.isPresent()) {
            userRepository.deleteUserFeedback(userId);
        }
        Optional<?> checkStoryReflections = userRepository.checkStoryReflections(userId);
        if (checkStoryReflections.isPresent()) {
            userRepository.deleteStoryReflections(userId);
        }
        userRepository.deleteById(userId);
        userRepository.foreignKeyCheckEnable();
        return true;
    }

    @Override
    public boolean resetUserInteraction(int userId) {
        userRepository.findById(userId).orElseThrow(() -> new EntityNotFoundException(USER_NOT_FOUND_ERROR + userId));
        Optional<?> checkReaction = userRepository.checkStoriesReaction(userId);
        if (checkReaction.isPresent()) {
            userRepository.deleteStoryReaction(userId);
        }
        Optional<?> checkStoryUserInteraction = userRepository.checkStoriesUserInteraction(userId);
        if (checkStoryUserInteraction.isPresent()) {
            userRepository.deleteStoryUserInteraction(userId);
        }
        Optional<?> checkSaveStoryAndReacts = userRepository.checkSaveStoryAndReacts(userId);
        if (checkSaveStoryAndReacts.isPresent()) {
            userRepository.deleteSaveStoryAndReacts(userId);
        }
        return true;
    }

    @Override
    public boolean clearReflectionAndNotes(int userId) {
        userRepository.findById(userId).orElseThrow(() -> new EntityNotFoundException(USER_NOT_FOUND_ERROR + userId));

        //Clear Reflections
        Optional<?> checkStoryReflections = userRepository.checkStoryReflections(userId);
        if (checkStoryReflections.isPresent()) {
            userRepository.deleteStoryReflections(userId);
        }

        //Clear notes
        Optional<?> checkNotes = userRepository.checkNotes(userId);
        if(checkNotes.isPresent()){
            List<Object[]> noteIds = userRepository.noteIds(userId);
            for (Object[] noteId : noteIds){
                Integer noteID = (Integer) noteId[0];
                userRepository.deleteNotePromptByNoteId(noteID);
            }
            userRepository.deleteNotesByUserId(userId);
        }

        return true;
    }

    public Tags getTag(int id) {
        return tagRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Tag not found with id: "+ id));
    }
    public Triggers getTrigger(int id) {
        return triggersRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Trigger not found with id: "+id));
    }
    public List<Tags> getTagList(List<Integer> tagIds) {
        List<Tags> tagList = new ArrayList<>();
        for (Integer id : tagIds) {
            Tags dto = getTag(id);
            tagList.add(dto);
        }
        return tagList;
    }
    public List<Triggers> getTriggerList(List<Integer> triggerIds) {
        List<Triggers> triggerList = new ArrayList<>();
        for (Integer id : triggerIds) {
            Triggers dto = getTrigger(id);
            triggerList.add(dto);
        }
        return triggerList;
    }
    private void saveUserTags(UserEntity userEntity, List<Tags> tagDTOList) {
        List<TagsUserMap> tagsUserMaps = new ArrayList<>();
        tagDTOList.stream().forEach(tag -> {
            TagsUserMap tagsUserMap = TagsUserMap.builder().tagId(tag.getTagId()).tagName(tag.getTagName())
                    .userEntity(userEntity).build();
            this.tagsRepository.save(tagsUserMap);
            tagsUserMaps.add(tagsUserMap);
        });
        userEntity.setUserTag(tagsUserMaps);
    }
    private void saveUserTriggers(UserEntity userEntity, List<Triggers> triggerDTOS) {
        List<TriggersUserMap> triggerUserMaps = new ArrayList<>();
        triggerDTOS.stream().forEach(trigger -> {
            TriggersUserMap triggersUserMap = TriggersUserMap.builder()
                    .triggerId(trigger.getTriggerId())
                    .triggerName(trigger.getTriggerName())
                    .userEntity(userEntity).build();
            this.triggerRepository.save(triggersUserMap);
            triggerUserMaps.add(triggersUserMap);
        });
        userEntity.setTriggers(triggerUserMaps);
    }

    @Override
    public ExistingUserDTO checkExistingUser(UserLoginRequestDto requestDto, HttpServletResponse response) throws Exception {
        try {
            ExistingUserDTO existingUser = new ExistingUserDTO();
            Optional<UserEntity> userExist;
            if (requestDto.getUserEmail() != null) {
                userExist = userRepository.findByUserEmail(requestDto.getUserEmail());
                userExist.ifPresent(userEntity1 -> {
                    if (userEntity1.isEmailLogin()) {
                        userEntity1.setEmailLogin(true);
                    }
                    userRepository.save(userEntity1);
                });
            } else {
                userExist = userRepository.findByUserMobile(requestDto.getUserMobile());
                userExist.ifPresent(userEntity1 -> {
                    userEntity1.setEmailLogin(userEntity1.isEmailLogin());
                    userRepository.save(userEntity1);
                });
            }
            userExist.ifPresent(userEntity -> {
                existingUser.setUserExists("TRUE");
                existingUser.setUserId(userEntity.getUserId());
                existingUser.setJwtToken(jwtUtils.generateToken(userEntity));
                existingUser.setEmailLogin(userEntity.isEmailLogin());
                //set user cookie
                cookieManager.removeUserCookies(response);
                cookieManager.setUserTypeCookie(response, VisitorEnum.USER.toString());
                cookieManager.setLoginTimestampCookie(response);
                cookieManager.setJwtCookie(response, existingUser.getJwtToken());
                cookieManager.setAvatarFilePathCookie(response, userEntity.getUserAvatar());
            });
            if (userExist.isEmpty()) {
                logger.error("User does not exist");
                existingUser.setUserExists("FALSE");
            }
            return existingUser;
        }catch (Exception e){
            logger.error("Error checking existing user: {}", e.getMessage());
            return null;
        }
    }

    @Override
    @Transactional
    public ResponseEntity<Map<String, String>> updateLanguage(int userId, LanguageEnum newLanguage) {
        // Retrieve the submission by ID from the database
        UserEntity userEntity = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException(USER_NOT_FOUND_ERROR + userId));
        // Update the status field
        userEntity.setLanguageEnum(newLanguage);
        // Save the updated submission
        UserEntity saveUserEntity = userRepository.save(userEntity);

        Map<String, String> response = new HashMap<>();
        response.put(MESSAGE_VAR, "Language updated successfully");
        response.put("jwtToken", jwtUtils.generateToken(saveUserEntity));

        return ResponseEntity.ok().body(response);
    }
    @Override
    public ResponseEntity<Map<String, String>> updateUserParticipantStatus(int userId, boolean isParticipant) {
        UserEntity user = userRepository.findById(userId).orElseThrow(()-> new EntityNotFoundException(USER_NOT_FOUND_ERROR + userId));
        user.setIsParticipant(isParticipant);
        try {
            userRepository.save(user);
            String responseMsg = "Updated successfully";
            Map<String, String> responseBody = new HashMap<>();
            responseBody.put("message", responseMsg);
            return ResponseEntity.ok().body(responseBody);
        }catch (DataAccessException ex) {
            String responseMsg = "Update failed due to a database error";
            Map<String, String> responseBody = new HashMap<>();
            responseBody.put("message", responseMsg);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(responseBody);
        }
    }

    @Override
    public ResponseEntity<byte[]> downloadAllUserData() {
        try {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            XSSFWorkbook workbook = new XSSFWorkbook();

            createSheet1(workbook, "User master");
            createSheet2(workbook, "Story interaction");
            createSheet3(workbook, "SBR content");
            createSheet4(workbook, "Submission questionnaire");

            workbook.write(outputStream);
            workbook.close();

            byte[] bytes = outputStream.toByteArray();
            String date = LocalDate.now().format(DateTimeFormatter.ofPattern("dd_MMM_yyyy"));
            String fileName = "BAATCHEET_USERS_DATA_"+date+".xlsx";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
            headers.setContentDispositionFormData("attachment", fileName);

            return new ResponseEntity<>(bytes, headers, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private void createSheet1(XSSFWorkbook workbook, String sheetName) throws Exception {
        Sheet sheet = workbook.createSheet(sheetName);
        Row headerRow = sheet.createRow(0);
        headerRow.createCell(0).setCellValue("User");
        headerRow.createCell(1).setCellValue("Full name");
        headerRow.createCell(2).setCellValue("Stories Read");
        headerRow.createCell(3).setCellValue("Stories submit");
        headerRow.createCell(4).setCellValue("Email");
        headerRow.createCell(5).setCellValue("Mobile Number");
        headerRow.createCell(6).setCellValue("Age");
        headerRow.createCell(7).setCellValue("Gender");
        headerRow.createCell(8).setCellValue("Community");
        headerRow.createCell(9).setCellValue("City");
        headerRow.createCell(10).setCellValue("State");
        headerRow.createCell(11).setCellValue("Stories Bookmarked");
        headerRow.createCell(12).setCellValue("Reflection count");

        List<UserListDTO> userList = authorDetailService.getUserList();
        for (int i = 0; i < userList.size(); i++) {
            int userId = userList.get(i).getUserId();
            Row row = sheet.createRow(i+1);
            row.createCell(0).setCellValue(userId);
            row.createCell(1).setCellValue(userList.get(i).getName());
            row.createCell(2).setCellValue(userList.get(i).getReadStory());
            row.createCell(3).setCellValue(userList.get(i).getStorySubmitted());
            row.createCell(4).setCellValue(userList.get(i).getEmail() != null ? userList.get(i).getEmail() : " ");
            row.createCell(5).setCellValue(userList.get(i).getMobile() != 0 ? String.valueOf(userList.get(i).getMobile()) : " ");
            row.createCell(6).setCellValue(userList.get(i).getAge());
            row.createCell(7).setCellValue(userList.get(i).getGender().name());
            StringBuilder community = new StringBuilder();

            for(int n=0;n < userList.get(i).getUserCommunity().size();n++) {
                community.append(userList.get(i).getUserCommunity().get(n).getCommunityName());
                if (n < userList.get(i).getUserCommunity().size()-1)
                    community.append(", ");
            }

            row.createCell(8).setCellValue(community.toString());
            row.createCell(9).setCellValue(userList.get(i).getCity() != null ? userList.get(i).getCity() : " -- ");
            row.createCell(10).setCellValue(userList.get(i).getState() != null ? userList.get(i).getState() : " -- ");

            //Stories bookmarked count
            int savedStoriesCount = savedStoryRepository.findSavedStoriesByUserId(userId).size();

            //Reflection count
            List<Integer> storyId = userNotesRepository.getStoryId(userId);
            List<StoryReflectionDTO> storyReflectionsList = new ArrayList<>();
            int userLanguage = userRepository.getUserLanguage(userId).intValue();
            for (Integer storyID : storyId){
                String storyTitle = userNotesRepository.fetchRegionalTitle(storyID, userLanguage);
                if (storyTitle == null || storyTitle.isBlank()) {
                    storyTitle = userNotesRepository.storyTitle(storyID);
                }
                Integer reflectionCount = userNotesRepository.getReflectionCount(userId, storyID);
                Timestamp reflectionUpdateTime = userNotesRepository.getReflectionUpdateTime(userId, storyID);
                storyReflectionsList.add(
                        StoryReflectionDTO.builder()
                                .storyId(storyID)
                                .storyTitle(storyTitle)
                                .reflectionCount(reflectionCount)
                                .updatedOn(reflectionUpdateTime)
                                .build()
                );
            }

            row.createCell(11).setCellValue(savedStoriesCount);
            row.createCell(12).setCellValue(storyReflectionsList.size());

        }
    }

    private void createSheet2(XSSFWorkbook workbook, String sheetName) {
        Sheet sheet = workbook.createSheet(sheetName);
        Row headerRow = sheet.createRow(0);
        headerRow.createCell(0).setCellValue("User Id");
        headerRow.createCell(1).setCellValue("Research participant");
        headerRow.createCell(2).setCellValue("Story Id");
        headerRow.createCell(3).setCellValue("Has Reaction");
        headerRow.createCell(4).setCellValue("reactEmotional");
        headerRow.createCell(5).setCellValue("reactInspiring");
        headerRow.createCell(6).setCellValue("reactRelatable");
        headerRow.createCell(7).setCellValue("reactHopeful");
        headerRow.createCell(8).setCellValue("reactHelpFul");
        headerRow.createCell(9).setCellValue("hasSBR");

        List<UserEntity> userList = userRepository.findAll();
        int count=1;
        for (UserEntity user : userList) {
            List<Integer> storyIdList = savedStoryRepository.getStoryIdFromInteraction(user.getUserId());

            for (Integer id : storyIdList) {
                List<Integer> reactionList = savedStoryRepository.getReactionType(id, user.getUserId());
                String hasSBR = null;
                Optional<List<Object[]>> reflectionList = userRepository.getStoryReflectionByStoryId(user.getUserId(), id);
                if (reflectionList.isPresent() && !reflectionList.get().isEmpty())
                    hasSBR = "Yes";
                else
                    hasSBR = "No";
                Row row = sheet.createRow(count);
                int hopeful = 0, inspiring = 0, helpful = 0, relatable = 0, emotional = 0;
                if (!reactionList.isEmpty()) {
                    for (int reaction : reactionList) {

                        row.createCell(0).setCellValue(user.getUserId());
                        row.createCell(1).setCellValue((user.getIsParticipant() != null && user.getIsParticipant().equals(true)) ? "Yes" : "No");
                        row.createCell(2).setCellValue(id);
                        row.createCell(3).setCellValue("Yes");

                        if (reaction == 0)
                            hopeful++;
                        else if (reaction == 1)
                            inspiring++;
                        else if (reaction == 2)
                            helpful++;
                        else if (reaction == 3)
                            relatable++;
                        else if (reaction == 4)
                            emotional++;

                    }
                } else {
                    row.createCell(0).setCellValue(user.getUserId());
                    row.createCell(1).setCellValue((user.getIsParticipant() != null && user.getIsParticipant().equals(true)) ? "Yes" : "No");
                    row.createCell(2).setCellValue(id);
                    row.createCell(3).setCellValue("No");
                }
                row.createCell(4).setCellValue(hopeful);
                row.createCell(5).setCellValue(inspiring);
                row.createCell(6).setCellValue(helpful);
                row.createCell(7).setCellValue(relatable);
                row.createCell(8).setCellValue(emotional);
                row.createCell(9).setCellValue(hasSBR);
                count++;

            }

        }
    }

    private void createSheet3(XSSFWorkbook workbook, String sheetName) {
        try {
            Sheet sheet = workbook.createSheet(sheetName);
            Row headerRow = sheet.createRow(0);
            headerRow.createCell(0).setCellValue("User Id");
            headerRow.createCell(1).setCellValue("Research participant");
            headerRow.createCell(2).setCellValue("Story Id");
            headerRow.createCell(3).setCellValue("Option 1");
            headerRow.createCell(4).setCellValue("Option 2");
            headerRow.createCell(5).setCellValue("Option 3");
            headerRow.createCell(6).setCellValue("SBR Text");
            List<UserEntity> userList = userRepository.findAll();
            int count = 1;
            for (UserEntity user : userList) {
                List<Integer> storyIdList = userRepository.getStoryIdFromSBR(user.getUserId());
                for (Integer id : storyIdList) {
                    Optional<List<Object[]>> reflectionList = userRepository.getStoryReflectionByStoryId(user.getUserId(), id);
                    if (reflectionList.isPresent() && !reflectionList.get().isEmpty()) {
                        Row row = sheet.createRow(count);
                        for (int i = 0; i < reflectionList.get().size(); i++) {
                            row.createCell(0).setCellValue(user.getUserId());
                            row.createCell(1).setCellValue((user.getIsParticipant() != null && user.getIsParticipant().equals(true)) ? "Yes" : "No");
                            row.createCell(2).setCellValue(id.toString());
                            if (reflectionList.get().get(i)[1] != null && reflectionList.get().get(i)[0].toString().equals("1")) {
                                String reactionName = userRepository.fetchOptionName(Integer.parseInt(reflectionList.get().get(i)[1].toString()));
                                row.createCell(3).setCellValue(reactionName);
                            }
                            if (reflectionList.get().get(i)[1] != null && reflectionList.get().get(i)[0].toString().equals("2")) {
                                String reactionName = userRepository.fetchOptionName(Integer.parseInt(reflectionList.get().get(i)[1].toString()));
                                row.createCell(4).setCellValue(reactionName);
                            }
                            if (reflectionList.get().get(i)[1] != null && reflectionList.get().get(i)[0].toString().equals("3")) {
                                String valueStr = reflectionList.get().get(i)[1].toString();
                                if (isNumeric(valueStr)) {
                                    String reactionName = userRepository.fetchOptionName(Integer.parseInt(valueStr));
                                    row.createCell(5).setCellValue(reactionName);
                                } else {
                                    row.createCell(5).setCellValue(valueStr); // use as-is
                                }
                            }
                            if (reflectionList.get().get(i)[0].toString().equals("15")) {
                                String value = reflectionList.get().get(i)[1].toString();
                                row.createCell(6).setCellValue(value);
                            }
//                        if (reflectionList.get().get(i)[0].toString().equals("4"))
//                            row.createCell(7).setCellValue(reflectionList.get().get(i)[1].toString());
//                        if (reflectionList.get().get(i)[0].toString().equals("5"))
//                            row.createCell(8).setCellValue(reflectionList.get().get(i)[1].toString());
//                        if (reflectionList.get().get(i)[0].toString().equals("6"))
//                            row.createCell(9).setCellValue(reflectionList.get().get(i)[1].toString());
                        }
                        count++;
                    }
                }
            }
        }catch (Exception e) {
            logger.error("Error creating SBR content sheet: {}", e.getMessage());
        }
    }
    private boolean isNumeric(String str) {
        if (str == null) return false;
        try {
            Integer.parseInt(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    private void createSheet4(XSSFWorkbook workbook, String sheetName) {
        Sheet sheet = workbook.createSheet(sheetName);
        Row headerRow = sheet.createRow(0);
        headerRow.createCell(0).setCellValue("User Id");
        headerRow.createCell(1).setCellValue("Research participant");
        headerRow.createCell(2).setCellValue("Submission Id");
        headerRow.createCell(3).setCellValue("Empowered");
        headerRow.createCell(4).setCellValue("Anxious");
        headerRow.createCell(5).setCellValue("ExperiencePositive");
        headerRow.createCell(6).setCellValue("Comments");

        List<UserEntity> userList = userRepository.findAll();

        int count=1;
        for (UserEntity user: userList) {
            List<Object[]> submissionList = userNotesRepository.submission(user.getUserId());
            for (Object[] objects : submissionList) {
                Optional<List<SubmissionFeedback>> submissionFeedback = submissionFeedbackRepository.findBySubmissionId(Integer.parseInt(objects[0].toString()));
                if (submissionFeedback.isPresent() && !submissionFeedback.get().isEmpty()) {
                    Row row = sheet.createRow(count);
                    for (int j = 0; j < submissionFeedback.get().size(); j++) {
                        row.createCell(0).setCellValue(user.getUserId());
                        row.createCell(1).setCellValue((user.getIsParticipant() != null && user.getIsParticipant().equals(true)) ? "Yes" : "No");
                        row.createCell(2).setCellValue(objects[0].toString());

                        if (submissionFeedback.get().get(j).getQuestions().getQuestionId() == 16) {
                            String optionName = userRepository.fetchOptionName(Integer.parseInt(submissionFeedback.get().get(j).getAnswerText()));
                            row.createCell(3).setCellValue(optionName);
                        }
                        if (submissionFeedback.get().get(j).getQuestions().getQuestionId() == 17) {
                            String optionName = userRepository.fetchOptionName(Integer.parseInt(submissionFeedback.get().get(j).getAnswerText()));
                            row.createCell(4).setCellValue(optionName);
                        }
                        if (submissionFeedback.get().get(j).getQuestions().getQuestionId() == 18) {
                            String optionName = userRepository.fetchOptionName(Integer.parseInt(submissionFeedback.get().get(j).getAnswerText()));
                            row.createCell(5).setCellValue(optionName);
                        }
                        if (submissionFeedback.get().get(j).getQuestions().getQuestionId() == 19)
                            row.createCell(6).setCellValue(submissionFeedback.get().get(j).getAnswerText());

                    }
                    count++;
                }
            }
        }
    }
    @Override
    public UserEntity loadUserByUsername(String identifier) throws UsernameNotFoundException {
        logger.debug("Loading user by username: {}", identifier);

        // First, try to find user by email
        Optional<UserEntity> user = userRepository.findByUserEmail(identifier);
        if (user.isPresent()) {
            logger.debug("User found by email: {}", user.get());
            return user.get();
        }

        try {
            Long mobileNumber = Long.valueOf(identifier.trim()); // Convert to Long
            logger.debug("Trying to find user by mobile number: {}", mobileNumber);
            user = userRepository.findByUserMobile(mobileNumber);
            if (user.isPresent()) {
                logger.debug("User found by mobile number: {}", user.get());
                return user.get();
            }
        } catch (NumberFormatException e) {
            logger.error("Failed to convert identifier to mobile number: {}", identifier);
            throw new UsernameNotFoundException("Invalid mobile number format: " + identifier);
        }

        logger.debug("User not found with identifier: {}", identifier);
        throw new UsernameNotFoundException("User not found with identifier: " + identifier);
    }
}
