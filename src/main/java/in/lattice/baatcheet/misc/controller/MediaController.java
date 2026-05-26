package in.lattice.baatcheet.misc.controller;

import in.lattice.baatcheet.exception.ApiResponse;
import in.lattice.baatcheet.misc.service.MediaService;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/media")
@CrossOrigin
public class MediaController {
    @Autowired
    private ObservationRegistry observationRegistry;
    @Autowired
    private MediaService mediaService;
    @GetMapping("/file/{filename:.+}")
    public ResponseEntity<Resource> serveFile(@PathVariable String filename) {
        Observation observation = Observation.createNotStarted("ViewImage", observationRegistry);
        return observation.observe(() -> {
            Resource resource = mediaService.serveFile(filename);
            String fileExt = filename.substring(filename.lastIndexOf(".") + 1);
            if (resource.exists() && resource.isReadable()) {
                HttpHeaders responseHeaders = new HttpHeaders();
                if ("pdf".equalsIgnoreCase(fileExt))
                    responseHeaders.setContentType(MediaType.APPLICATION_PDF);
                else if (List.of("jpg", "jpeg", "png", "gif").contains(fileExt.toLowerCase()))
                    responseHeaders.setContentType(MediaType.IMAGE_JPEG);
                else if (List.of("mp3", "wav", "ogg").contains(fileExt.toLowerCase()))
                    responseHeaders.setContentType(MediaType.APPLICATION_OCTET_STREAM);
                else if (List.of("mp4", "avi", "mkv").contains(fileExt.toLowerCase()))
                    responseHeaders.setContentType(MediaType.APPLICATION_OCTET_STREAM);
                responseHeaders.set(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"");
                return ResponseEntity.ok()
                        .headers(responseHeaders)
                        .body(resource);
            } else {
                return ResponseEntity.notFound().build();
            }
        });
    }
    @GetMapping("/file/download/{filename:.+}")
    public ResponseEntity<Resource> downloadFile(@PathVariable String filename) {
        Observation observation = Observation.createNotStarted("DownloadImage", observationRegistry);
        return observation.observe(() -> {
            Resource resource = mediaService.serveFile(filename);
            String fileExt = filename.substring(filename.lastIndexOf(".") + 1);
            if (resource.exists() && resource.isReadable()) {
                HttpHeaders responseHeaders = new HttpHeaders();
                // Set content type based on file extension
                if ("pdf".equalsIgnoreCase(fileExt)) {
                    responseHeaders.setContentType(MediaType.APPLICATION_PDF);
                } else if (List.of("jpg", "jpeg", "png", "gif").contains(fileExt.toLowerCase())) {
                    responseHeaders.setContentType(MediaType.IMAGE_JPEG);
                } else if (List.of("mp3", "wav", "ogg").contains(fileExt.toLowerCase())) {
                    responseHeaders.setContentType(MediaType.APPLICATION_OCTET_STREAM);
                } else if (List.of("mp4", "avi", "mkv").contains(fileExt.toLowerCase())) {
                    responseHeaders.setContentType(MediaType.APPLICATION_OCTET_STREAM);
                }
                responseHeaders.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"");
                return ResponseEntity.ok()
                        .headers(responseHeaders)
                        .body(resource);
            } else {
                return ResponseEntity.notFound().build();
            }
        });
    }
    @PostMapping
    public ResponseEntity<?> uploadFile(@RequestParam MultipartFile file){
        Observation observation = Observation.createNotStarted("UploadMedia", observationRegistry);
        return observation.observe(() -> mediaService.uploadFile(file));
    }

    @PostMapping("/file/cleanup")
    public ResponseEntity<?> removeInactiveMedia() throws IOException {
        int filesRemoved = mediaService.mediaCleanUp();
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("Total Files removed :"+filesRemoved));
    }
}
