package in.lattice.baatcheet.author.controller;


import in.lattice.baatcheet.author.dto.AuthorDTO;
import in.lattice.baatcheet.author.service.AuthorService;
import in.lattice.baatcheet.exception.LocationNotFoundException;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/authors")
@CrossOrigin
public class AuthorController {
    private final AuthorService authorService;
    private final ObservationRegistry observationRegistry;
    @Autowired
    public AuthorController(AuthorService authorService, ObservationRegistry observationRegistry) {
        this.authorService = authorService;
        this.observationRegistry = observationRegistry;
    }

        @GetMapping
        public ResponseEntity<List<AuthorDTO>> getAllAuthors(@RequestHeader("Authorization") String token) {
            Observation observation = Observation.createNotStarted("AuthorList", observationRegistry);
            return observation.observe(() ->  this.authorService.getAuthors(token));
        }

    @PostMapping
    public ResponseEntity<AuthorDTO> createAuthorProfile(@RequestHeader("Authorization") String token, @Valid @RequestBody AuthorDTO authorDTO) throws Exception {
        Observation observation = Observation.createNotStarted("CreateAuthor", observationRegistry);
        return observation.observe(() -> {
            try {
                return this.authorService.createAuthorProfile(authorDTO, token);
            } catch (LocationNotFoundException e) {
                throw new RuntimeException(e);
            }
        });
    }

    @GetMapping("/{authorId}")
    public ResponseEntity<AuthorDTO> getAuthor(@RequestHeader("Authorization") String token, @PathVariable int authorId) throws Exception {
        Observation observation = Observation.createNotStarted("GetAuthor", observationRegistry);
        return observation.observe(() -> {
            AuthorDTO authorDTO = null;
            try {
                authorDTO = authorService.getAuthor(authorId, token);
            } catch (LocationNotFoundException e) {
                throw new RuntimeException(e);
            }
            return ResponseEntity.status(HttpStatus.OK).body(authorDTO);
        });
    }

    @PutMapping("/{authorId}")
    public ResponseEntity<AuthorDTO> updateAuthorProfile(@RequestHeader("Authorization") String token, @PathVariable int authorId, @RequestBody AuthorDTO authorDTO) throws Exception {
        Observation observation = Observation.createNotStarted("UpdateAuthor", observationRegistry);
        return observation.observe(() -> {
            try {
                return authorService.updateAuthorProfile(authorId, authorDTO, token);
            } catch (LocationNotFoundException e) {
                throw new RuntimeException(e);
            }
        });
    }

    @DeleteMapping("/{authorId}")
    public ResponseEntity<Map<String, String>> deleteAuthorProfileHandler(@PathVariable int authorId){
        Observation observation = Observation.createNotStarted("DeleteAuthor", observationRegistry);
        return observation.observe(() -> authorService.deleteAuthorProfile(authorId));
    }
}
