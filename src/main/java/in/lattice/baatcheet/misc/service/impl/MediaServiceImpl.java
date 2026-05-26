package in.lattice.baatcheet.misc.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import in.lattice.baatcheet.misc.constants.Constants;
import in.lattice.baatcheet.misc.dto.ApiResponse;
import in.lattice.baatcheet.misc.dto.MediaLinksDTO;
import in.lattice.baatcheet.misc.repository.LocationRepository;
import in.lattice.baatcheet.misc.service.MediaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.regex.Pattern;

@Service
public class MediaServiceImpl implements MediaService {

    @Value("${upload.path.url}")
    private String uploadPath;
    private static final Logger logger = LoggerFactory.getLogger(MediaServiceImpl.class);
    private final ResourceLoader resourceLoader;
    private final LocationRepository locationRepository;
    public MediaServiceImpl(ResourceLoader resourceLoader, LocationRepository locationRepository){
        this.locationRepository = locationRepository;
        this.resourceLoader = resourceLoader;
    }

    @Override
    public Resource serveFile(String filename) {
        String cleanFileName = StringUtils.cleanPath(filename);

//        For windows
        return resourceLoader.getResource("file:"+uploadPath+"/"+cleanFileName);
    }

    @Override
    public ResponseEntity<?> uploadFile(MultipartFile file) {
        String fileNameOnly = null;
        try {
            if (file.isEmpty()){
                return ResponseEntity.badRequest().body("File is Empty");
            }
            String fileName = file.getOriginalFilename();
            String filePath = uploadPath+ File.separator+fileName;
            file.transferTo(new File(filePath));

            //get filename extension
            String extension = "";
            if (fileName!= null) {
                extension = fileName.substring(fileName.lastIndexOf('.'));
            }
            //to store unique image always
            fileNameOnly = UUID.randomUUID()+extension;
            String uniqueFileName = uploadPath+File.separator+fileNameOnly;
            Files.move(Paths.get(filePath),Paths.get(uniqueFileName));

        }catch (Exception e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("File upload failed."+e.getMessage());
        }

        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("File uploaded successfully",fileNameOnly));
    }

    @Override
    public int mediaCleanUp() throws IOException {
        List<String> all  = collectAllActiveMedia();
        logger.info("-----------------------------------------------------------------------");
        logger.info("---------------------- Directory Files -------------------------------");

        List<String> allInDirectory = new ArrayList<>();
        File[] files = new File(uploadPath).listFiles();
        if (files != null) {
            for (File file : files) {
                logger.info(file.getName());
                allInDirectory.add(file.getName());
            }
            logger.info("Directory File size : {}",files.length);
        }
        allInDirectory.removeAll(all);

        logger.info("-------------------Media to remove (Size):{} -----------------",allInDirectory.size());
        int count =0;
        for (String filename :allInDirectory){
            Path path = Path.of(uploadPath+File.separator+filename);
            Files.delete(path);
                count++;
        }
        logger.info("Total files removed : {}",count);
        return count;

    }

    private List<String> collectAllActiveMedia(){
        HashMap<String,Set<String>> hashMap = new HashMap<>();
        hashMap.put("author media",extractMedia(locationRepository.authorMediaList()));
        hashMap.put("story Background card uri",extractMedia(locationRepository.storyBackgroundCardUri()));
        hashMap.put("section media",extractMedia(locationRepository.getSectionContentMedia()));
        hashMap.put("user submission media",extractFromSubmissionAndNotes(locationRepository.getMediaFromUserSubmission()));
        hashMap.put("User notes",extractFromSubmissionAndNotes(locationRepository.getMediaFromUserNotes()));
        hashMap.put("Submission Prompts media",extractMediaFromAll(locationRepository.getSubmissionPromptsMedia()));
        hashMap.put("note prompts",extractMediaFromAll(locationRepository.getNotePromptsMedia()));
        hashMap.put("submission feedback",extractMediaFromAll(locationRepository.getSubmissionFeedbackMedia()));
        hashMap.put("story reflection",extractMediaFromAll(locationRepository.getStoryReflectionMedia()));

        int total = 0;
        int valid = 0;
        List<String> allMediaLinks = new ArrayList<>();
        for (Map.Entry<String,Set<String>> entry :  hashMap.entrySet()){
            logger.info("---------------- {} -----------------",entry.getKey());
            logger.info("Size : {}",entry.getValue().size());
            allMediaLinks.addAll(entry.getValue());
            entry.getValue().forEach(logger::info);
            for (String value : entry.getValue()){
                if (Pattern.matches(Constants.FILE_NAME_FORMAT_REGEX,value)) {
                    valid++;
                }
            }
            total+=entry.getValue().size();
        }
        logger.info("Total Active files :{}",total);
        logger.info("Total Valid Active files :{}",valid);
        return allMediaLinks;
    }

    public Set<String> extractMedia(List<Object[]> queryResult){
        Set<String> mediaList = new HashSet<>();
        for (Object[] object : queryResult){
            if (object!=null && object.length>0) {
                String value = (String) object[0];
                if (!value.equals("0") && !value.equals("1") && !value.equals("2") && !value.equals("3")
                        && !value.equals("4") && !value.equals("5") && !value.equals("6") && !value.equals("7")
                        && !value.equals("8") && !value.equals("9") && !value.equals("10") && !value.trim().isEmpty()) {
                        mediaList.add(value);
                }
            }
        }
        return mediaList;
    }

    private Set<String> extractMediaFromAll(List<Object[]> queryResult){
        Set<String> mediaList = new HashSet<>();
        for (Object[] object : queryResult){
            if (object!=null && object.length>0) {
                String value = (String) object[1];
                if (value!=null && !value.trim().isEmpty()) {
                    List<MediaLinksDTO> mediaLinksDTOList = convertToMediaLinkJSON(value);
                    if (mediaLinksDTOList != null)
                        mediaLinksDTOList.forEach(mediaLinksDTO -> mediaList.add(mediaLinksDTO.getLinkUrl()));
                }
            }
        }
        return mediaList;
    }

    private Set<String> extractFromSubmissionAndNotes(List<Object[]> queryResult) {
        Set<String> mediaList = new HashSet<>();
        for (Object[] object : queryResult) {
            if (object != null && object.length > 1) {
                processValue(object[0], mediaList);
                processValue(object[1], mediaList);
            }
        }
        return mediaList;
    }
    private void processValue(Object value, Set<String> mediaList) {
        if (value instanceof String strValue && isValidString(strValue)) {
            List<MediaLinksDTO> mediaLinksDTOList = convertToMediaLinkJSON(strValue);
            if (mediaLinksDTOList != null) {
                mediaLinksDTOList.forEach(mediaLinksDTO -> mediaList.add(mediaLinksDTO.getLinkUrl()));
            }
        }
    }
    private boolean isValidString(String str) {
        return str != null && !str.trim().isEmpty();
    }


    public List<MediaLinksDTO> convertToMediaLinkJSON(String mediaLink) {
        List<MediaLinksDTO> mediaLinksDTOList = new ArrayList<>();
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            if (mediaLink != null)
                mediaLinksDTOList = objectMapper.readValue(mediaLink, new TypeReference<List<MediaLinksDTO>>() {});
        } catch (JsonProcessingException jpe) {
            logger.error("Failed to parse media link JSON", jpe);
        }
        return mediaLinksDTOList;
    }
}
