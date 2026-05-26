package in.lattice.baatcheet.misc.controller;


import in.lattice.baatcheet.misc.dto.LocationDTO;
import in.lattice.baatcheet.misc.service.LocationService;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/locations")
@CrossOrigin
public class LocationController
{
    private final LocationService locationService;
    private final ObservationRegistry observationRegistry;

    public LocationController(LocationService locationService, ObservationRegistry observationRegistry) {
        this.locationService = locationService;
        this.observationRegistry = observationRegistry;
    }

    @GetMapping(value = "/{type}" ,produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<LocationDTO>> getAllCountriesOrStatesOrCities(@PathVariable Integer type){
        Observation observation = Observation.createNotStarted("LocationType", observationRegistry);
        return observation.observe(() -> {
            List<LocationDTO> list = locationService.getAllCountriesOrStatesOrCities(type);
            return ResponseEntity.status(HttpStatus.OK).body(list);
        });
    }

    @GetMapping(value = "/{type}/{locationId}",produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<LocationDTO>> getAllStatesOrCities(@PathVariable Integer type, @PathVariable Integer locationId){
        Observation observation = Observation.createNotStarted("GetLocationById", observationRegistry);
        return observation.observe(() -> {
            List<LocationDTO> list = locationService.getAllStatesOrCities(type, locationId);
            return ResponseEntity.status(HttpStatus.OK).body(list);
        });
    }

    @PostMapping
    public ResponseEntity<LocationDTO> addLocation(@RequestBody LocationDTO locationDTO){
        Observation observation = Observation.createNotStarted("AddLocation", observationRegistry);
        return observation.observe(() -> {
            LocationDTO location = locationService.addLocation(locationDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(location);
        });
    }

    @GetMapping("/all")
    public ResponseEntity<List<LocationDTO>> getAllLocations(){
        Observation observation = Observation.createNotStarted("AllLocation", observationRegistry);
        return observation.observe(() -> {
            List<LocationDTO> locations = locationService.getAllLocations();
            return ResponseEntity.status(HttpStatus.OK).body(locations);
        });
    }

    @GetMapping
    public ResponseEntity<LocationDTO> getAnyLocation(@RequestParam("locationId") int locationId){
        Observation observation = Observation.createNotStarted("LocationById", observationRegistry);
        return observation.observe(() -> {
            LocationDTO location = locationService.getAnyLocation(locationId);
            return ResponseEntity.status(HttpStatus.OK).body(location);
        });
    }

}
