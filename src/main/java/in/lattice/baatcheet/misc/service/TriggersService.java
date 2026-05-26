package in.lattice.baatcheet.misc.service;


import in.lattice.baatcheet.exception.ApiResponse;
import in.lattice.baatcheet.misc.dto.MergeDTO;
import in.lattice.baatcheet.misc.dto.TriggerListDTO;
import in.lattice.baatcheet.misc.dto.TriggersDTO;
import in.lattice.baatcheet.misc.entity.Triggers;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface TriggersService {
    List<Triggers> getAllActiveAndInactiveTriggers();

    Triggers addTriggers(TriggersDTO triggersDTO);

    Triggers getTrigger(int id);

    Triggers updateTrigger(TriggersDTO triggersDTO, Integer id);

    ResponseEntity<ApiResponse> activateOrDeactivate(int id, boolean value);

    List<Triggers> getAllActiveTriggers();
    List<TriggerListDTO> getTriggersForAdmin(String token);
    Triggers deleteTriggerById(int triggerId, String token);

    Triggers mergeTriggers(MergeDTO mergeDTO);
}
