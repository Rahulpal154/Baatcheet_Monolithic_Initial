package in.lattice.baatcheet.misc.service.impl;


import in.lattice.baatcheet.exception.InvalidInputException;
import in.lattice.baatcheet.exception.ResourceNotFoundException;
import in.lattice.baatcheet.misc.dto.LocationDTO;
import in.lattice.baatcheet.misc.entity.Location;
import in.lattice.baatcheet.misc.enums.Type;
import in.lattice.baatcheet.misc.repository.LocationRepository;
import in.lattice.baatcheet.misc.service.LocationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class LocationServiceImpl implements LocationService {

    @Autowired
    private LocationRepository locationRepository;

    @Override
    public List<LocationDTO> getAllCountriesOrStatesOrCities(Integer type) {
        checkType(type);
        List<Location> locations = locationRepository.findAllByType(Type.values()[type]);
        List<LocationDTO> list = new ArrayList<>();
        if (!locations.isEmpty()) {
            for (Location loc : locations) {
                LocationDTO locationDTO = LocationDTO.builder().locationId(loc.getLocationId())
                        .locationName(loc.getLocationName()).locationType(loc.getType().ordinal())
                        .parentId(loc.getParentId()).build();
                list.add(locationDTO);
            }
        }
        return list;
    }

    @Override
    public List<LocationDTO> getAllStatesOrCities(Integer type, Integer locationId) {
        Location location = locationRepository.findById(locationId).orElseThrow(()-> new ResourceNotFoundException("Not a Valid Location id"));
        checkType(type);
        Type type1 = Type.values()[type];
        if ( type1.equals(Type.STATE) && !location.getType().equals(Type.COUNTRY)){
            throw new ResourceNotFoundException("Country Not Found with id :"+locationId);
        }
        if (type1.equals(Type.CITY) && !location.getType().equals(Type.STATE)){
            throw new ResourceNotFoundException("State Not Found with id :"+locationId);
        }
        List<Location> list = locationRepository.findLocationByParentId(locationId);

        return list.stream().map(loc ->
                LocationDTO.builder().locationId(loc.getLocationId()).locationName(loc.getLocationName())
                        .parentId(loc.getParentId()).locationType(loc.getType().ordinal()).build()).toList();
    }





    @Override
    public LocationDTO addLocation(LocationDTO locationDTO) {
        checkType(locationDTO.getLocationType());
        Type type = Type.values()[locationDTO.getLocationType()];
        if (type.equals(Type.STATE) || type.equals(Type.CITY)){
            Location location = locationRepository.findById(locationDTO.getParentId()).
                    orElseThrow(() -> new ResourceNotFoundException("Invalid parent Id"));
            if (type.equals(Type.STATE) && !location.getType().equals(Type.COUNTRY)){
                throw new InvalidInputException("Not a valid Country id :"+locationDTO.getParentId());
            }
            if (type.equals(Type.CITY) && !location.getType().equals(Type.STATE)){
                throw new InvalidInputException("Not a valid State id :"+locationDTO.getParentId());
            }
        }

        if (type.equals(Type.COUNTRY) || type.equals(Type.OTHER)){
            if (locationDTO.getParentId()!=0){
                throw new InvalidInputException("Invalid parent Id");
            }
        }
        Location location = Location.builder().locationName(locationDTO.getLocationName()).type(Type.values()[locationDTO.getLocationType()])
                .parentId(locationDTO.getParentId()).build();

        Location savedLoc = locationRepository.save(location);
        return LocationDTO.builder().locationId(savedLoc.getLocationId())
                .locationName(savedLoc.getLocationName()).locationType(savedLoc.getType().ordinal()).parentId(savedLoc.getParentId()).build();
    }

    @Override
    public LocationDTO getAnyLocation(int locationId) {
        Location location = locationRepository.findById(locationId).orElseThrow(()->new ResourceNotFoundException("Location id not found :"+locationId));
        return LocationDTO.builder().locationId(location.getLocationId())
                .locationName(location.getLocationName()).locationType(location.getType().ordinal())
                .parentId(location.getParentId()).build();
    }

    @Override
    public List<LocationDTO> getAllLocations() {
        List<Location> locations = locationRepository.findAll();
        return locations.stream().map(location -> LocationDTO.builder()
                .locationId(location.getLocationId()).locationName(location.getLocationName())
                .locationType(location.getType().ordinal()).parentId(location.getParentId()).build()).toList();
    }

    private void checkType(int type){
        if (type<0 || type>3){
            throw new InvalidInputException("Invalid type");
        }
    }

}
