package in.lattice.baatcheet.misc.controller;


import in.lattice.baatcheet.exception.ApiResponse;
import in.lattice.baatcheet.misc.dto.MergeDTO;
import in.lattice.baatcheet.misc.dto.TriggerListDTO;
import in.lattice.baatcheet.misc.dto.TriggersDTO;
import in.lattice.baatcheet.misc.entity.Triggers;
import in.lattice.baatcheet.misc.service.TriggersService;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/triggers")
@CrossOrigin
public class TriggersController {
    private final TriggersService triggersService;
    private final ObservationRegistry observationRegistry;
    public TriggersController(TriggersService triggersService, ObservationRegistry observationRegistry){
        this.triggersService = triggersService;
        this.observationRegistry = observationRegistry;
    }

    @GetMapping("/all")
    public ResponseEntity<List<Triggers>> getAllActiveAndInactiveTriggers(){
        Observation observation = Observation.createNotStarted("FetchTriggers", observationRegistry);
        return observation.observe(() -> {
            List<Triggers> list = triggersService.getAllActiveAndInactiveTriggers();
            return ResponseEntity.status(HttpStatus.OK).body(list);
        });
    }

    @GetMapping
    public ResponseEntity<List<Triggers>> getAllTriggers(){
        Observation observation = Observation.createNotStarted("FetchActiveTriggers", observationRegistry);
        return observation.observe(() -> {
            List<Triggers> list = triggersService.getAllActiveTriggers();
            return ResponseEntity.status(HttpStatus.OK).body(list);
        });
    }

    @PostMapping
    public ResponseEntity<Triggers> addTriggers( @Valid @RequestBody TriggersDTO triggersDTO){
        Observation observation = Observation.createNotStarted("AddTriggers", observationRegistry);
        return observation.observe(() -> {
            Triggers trigger = triggersService.addTriggers(triggersDTO);
            if (trigger != null)
                return ResponseEntity.status(HttpStatus.CREATED).body(trigger);
            else
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        });
    }

    @GetMapping("/{id}")
    public ResponseEntity<Triggers> getTriggers(@PathVariable int id){
        Observation observation = Observation.createNotStarted("FetchTrigger", observationRegistry);
        return observation.observe(() -> {
            Triggers trigger = triggersService.getTrigger(id);
            return ResponseEntity.status(HttpStatus.OK).body(trigger);
        });
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> updateTrigger(@Valid @RequestBody TriggersDTO triggersDTO, @PathVariable Integer id){
        Observation observation = Observation.createNotStarted("UpdateTrigger", observationRegistry);
        return observation.observe(() -> {
            Triggers trigger = triggersService.updateTrigger(triggersDTO, id);
            if (trigger != null)
                return ResponseEntity.status(HttpStatus.OK).body("Updated");
            else
                return ResponseEntity.status(HttpStatus.OK).body("trigger id not found");
        });
    }
    @PatchMapping("/deactivate/{id}")
    public ResponseEntity<ApiResponse> deactivate(@PathVariable int id){
        Observation observation = Observation.createNotStarted("DeactivateTrigger", observationRegistry);
        return observation.observe(() -> triggersService.activateOrDeactivate(id, false));
    }
    @PatchMapping("/activate/{id}")
    public ResponseEntity<ApiResponse> activate(@PathVariable int id){
        Observation observation = Observation.createNotStarted("ActivateTrigger", observationRegistry);
        return observation.observe(() -> triggersService.activateOrDeactivate(id, true));
    }

    @GetMapping("/admin")
    public ResponseEntity<List<TriggerListDTO>> getTriggersForAdmin(@RequestHeader("Authorization") String token){
        Observation observation = Observation.createNotStarted("FetchTriggersForAdmin", observationRegistry);
        return observation.observe(() -> {
            List<TriggerListDTO> triggers = triggersService.getTriggersForAdmin(token);
            return ResponseEntity.status(HttpStatus.OK).body(triggers);
        });
    }

    @DeleteMapping("/{triggerId}")
    public ResponseEntity<Triggers> deleteTriggerById(@RequestHeader("Authorization") String token, @PathVariable int triggerId){
        Observation observation = Observation.createNotStarted("DeleteTrigger", observationRegistry);
        return observation.observe(() -> {
            Triggers trigger = triggersService.deleteTriggerById(triggerId, token);
            return ResponseEntity.status(HttpStatus.OK).body(trigger);
        });
    }
    @PostMapping("/merge")
    public ResponseEntity<Triggers> mergeTags(@RequestBody MergeDTO mergeDTO){
        Observation observation = Observation.createNotStarted("MergeTriggers", observationRegistry);
        return observation.observe(() -> {
            Triggers mergedTrigger = triggersService.mergeTriggers(mergeDTO);
            return ResponseEntity.status(HttpStatus.OK).body(mergedTrigger);
        });
    }
}
