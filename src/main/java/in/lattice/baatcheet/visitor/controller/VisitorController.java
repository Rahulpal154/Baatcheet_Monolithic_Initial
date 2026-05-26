package in.lattice.baatcheet.visitor.controller;
import in.lattice.baatcheet.exception.EntityNotFoundException;
import in.lattice.baatcheet.visitor.dto.VisitorDTO;
import in.lattice.baatcheet.visitor.service.VisitorService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/visitor")
@CrossOrigin
public class VisitorController {
    private final VisitorService visitorService;
    public VisitorController(VisitorService visitorService){
        this.visitorService = visitorService;
    }
    @PostMapping
    public ResponseEntity<Object> addVisitor(){
        return visitorService.createVisitorId();

    }

    @PatchMapping("/language")
    public ResponseEntity<?> updateLanguage(@RequestBody VisitorDTO visitorDTO){
        try {
            return visitorService.updateLanguage(visitorDTO.getVisitorId(),visitorDTO.getLanguageEnum());
        }catch (EntityNotFoundException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }catch (Exception e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

}
