package in.lattice.baatcheet.author.service;


import in.lattice.baatcheet.author.dto.AuthorDTO;
import in.lattice.baatcheet.exception.LocationNotFoundException;
import in.lattice.baatcheet.exception.ResourceNotFoundException;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;

public interface AuthorService {
    ResponseEntity<List<AuthorDTO>> getAuthors(String token);

    ResponseEntity<AuthorDTO> createAuthorProfile(AuthorDTO author, String token) throws LocationNotFoundException, ResourceNotFoundException;

    AuthorDTO getAuthor(int authorId, String token) throws ResourceNotFoundException, LocationNotFoundException;

    ResponseEntity<AuthorDTO> updateAuthorProfile(int authorId, AuthorDTO author, String token) throws LocationNotFoundException;

    ResponseEntity<Map<String, String>> deleteAuthorProfile(int authorId);
}
