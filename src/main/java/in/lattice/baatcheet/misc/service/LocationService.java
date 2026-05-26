package in.lattice.baatcheet.misc.service;



import in.lattice.baatcheet.misc.dto.LocationDTO;

import java.util.List;

public interface LocationService {

    LocationDTO addLocation(LocationDTO locationDTO);

    List<LocationDTO> getAllLocations();

    List<LocationDTO> getAllCountriesOrStatesOrCities(Integer type);

    List<LocationDTO> getAllStatesOrCities(Integer type, Integer locationId);

    LocationDTO getAnyLocation(int locationId);
}
