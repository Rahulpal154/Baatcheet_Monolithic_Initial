package in.lattice.baatcheet.misc.service;

import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface MediaService {

    Resource serveFile(String filename);
    ResponseEntity<?> uploadFile(MultipartFile file);

    int mediaCleanUp() throws IOException;
}
