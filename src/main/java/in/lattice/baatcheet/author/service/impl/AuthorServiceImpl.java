package in.lattice.baatcheet.author.service.impl;


import in.lattice.baatcheet.author.dto.AuthorDTO;
import in.lattice.baatcheet.author.dto.CommunityDTO;
import in.lattice.baatcheet.author.entity.Author;
import in.lattice.baatcheet.author.entity.Community;
import in.lattice.baatcheet.author.enums.AuthorType;
import in.lattice.baatcheet.author.enums.CommunityEnum;
import in.lattice.baatcheet.author.repository.AuthorRepository;
import in.lattice.baatcheet.author.repository.CommunityRepository;
import in.lattice.baatcheet.author.service.AuthorService;
import in.lattice.baatcheet.common.GenderEnum;
import in.lattice.baatcheet.constants.ErrorMessage;
import in.lattice.baatcheet.exception.EntityNotFoundException;
import in.lattice.baatcheet.exception.LocationNotFoundException;
import in.lattice.baatcheet.exception.ResourceNotFoundException;
import in.lattice.baatcheet.misc.dto.LocationDTO;
import in.lattice.baatcheet.misc.repository.LocationRepository;
import in.lattice.baatcheet.misc.service.LocationService;
import jakarta.transaction.Transactional;
import org.springframework.http.*;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AuthorServiceImpl implements AuthorService {
    private final AuthorRepository authorRepository;
    private final CommunityRepository communityRepository;
    private final LocationRepository locationRepository;
    private final LocationService locationService;
    public AuthorServiceImpl(AuthorRepository authorRepository, CommunityRepository communityRepository,
                             LocationRepository locationRepository, LocationService locationService){
        this.authorRepository = authorRepository;
        this.communityRepository = communityRepository;
        this.locationRepository = locationRepository;
        this.locationService = locationService;
    }

    @Override
    public ResponseEntity<List<AuthorDTO>> getAuthors(String token) {
        List<AuthorDTO> authorDTOList = authorRepository.findAll().stream()
                .map(author -> {
                    try {
                        return authorToAuthorDTO(author);
                    } catch (Exception e) {
                        throw new EntityNotFoundException(e.getMessage());
                    }
                })
                .collect(Collectors.toList());
        Collections.reverse(authorDTOList);
        return ResponseEntity.ok(authorDTOList);
    }

    @Override
    @Transactional
    public ResponseEntity<AuthorDTO> createAuthorProfile(AuthorDTO authorDTO, String token) throws LocationNotFoundException, ResourceNotFoundException {
        // Save the author and communities
        Author author = authorFromAuthorDTO(addStateAndCity(authorDTO));

        if (author.getAuthorCountryId()!=null){
            LocationDTO location = getLocation(author.getAuthorCountryId());
            if (location.getLocationType()!=0){
                throw new ResourceNotFoundException("Invalid Country id :"+author.getAuthorCountryId());
            }
        }
        else {
            throw new ResourceNotFoundException("Country is required");
        }

        if (author.getAuthorGenderId().ordinal()!=0){
            author.setAuthorGenderName(author.getAuthorGenderId().toString());
        }
        author.setCreatedOn(LocalDateTime.now());
        author.setUpdatedOn(LocalDateTime.now());
        Author responseAuthorObj = this.authorRepository.save(author);
        List<Community> savedCommunity = saveAuthorCommunityFromAuthorDTO(authorDTO,responseAuthorObj);
        responseAuthorObj.setAuthorCommunity(savedCommunity);
        return ResponseEntity.status(HttpStatus.OK).body(authorToAuthorDTO(responseAuthorObj));
    }

    @Override
    public AuthorDTO getAuthor(int authorId, String token) throws ResourceNotFoundException, LocationNotFoundException {
        Author author = authorRepository.findById(authorId).orElseThrow(()->new ResourceNotFoundException(ErrorMessage.AUTHOR_NOT_FOUND_ERROR + authorId));
        return authorToAuthorDTO(author);
    }

    @Override
    @Transactional
    public ResponseEntity<AuthorDTO> updateAuthorProfile(int authorId, AuthorDTO authorDTO, String token) throws LocationNotFoundException {
        Author fetchedAuthor = authorRepository.findById(authorId).orElseThrow(()->new ResourceNotFoundException(ErrorMessage.AUTHOR_NOT_FOUND_ERROR + authorId));
        Author author = authorFromAuthorDTO(addStateAndCity(authorDTO));
        fetchedAuthor.setAuthorAvatar(author.getAuthorAvatar());
        fetchedAuthor.setAuthorName(author.getAuthorName());
        fetchedAuthor.setAuthorNameHi(author.getAuthorNameHi());
        fetchedAuthor.setAuthorAge(author.getAuthorAge());
        fetchedAuthor.setAuthorGenderId(author.getAuthorGenderId());
        fetchedAuthor.setAuthorGenderName(author.getAuthorGenderName());
        fetchedAuthor.setAuthorCountryId(author.getAuthorCountryId());
        fetchedAuthor.setAuthorStateId(author.getAuthorStateId());
        fetchedAuthor.setAuthorCityId(author.getAuthorCityId());
        fetchedAuthor.setAuthorType(AuthorType.ADMIN_AUTHOR);
        fetchedAuthor.setUpdatedOn(LocalDateTime.now());
        Author updatedAuthor = authorRepository.save(fetchedAuthor);

        List<Community> fetchedCommunity = communityRepository.findByAuthor(updatedAuthor);
        for (Community community: fetchedCommunity) {
            communityRepository.deleteById(community.getAcId());
        }
        updatedAuthor.setAuthorCommunity(saveAuthorCommunityFromAuthorDTO(authorDTO,fetchedAuthor));

        return ResponseEntity.status(HttpStatus.OK).body(authorToAuthorDTO(updatedAuthor));
    }
    private AuthorDTO authorToAuthorDTO(Author author) throws LocationNotFoundException {
        String genderAbv = getGenderAbv(author);
        LocationDTO cityLocation = null;
        LocationDTO countryLocation = null;
        LocationDTO stateLocation = null;
        String countryName = null;
        String stateName = null;
        String cityName = null;
        if(author.getLocationId() != null && author.getLocationId() != 0) {
            LocationDTO location = getLocation(author.getLocationId());
            if (location != null) {
                author.setLocationName(location.getLocationName());
            }
            assert location != null;
            if(location.getLocationType() == 2){
                cityLocation = getLocation(location.getLocationId());
                cityName = cityLocation.getLocationName();
                stateLocation = getLocation(cityLocation.getParentId());
                stateName = stateLocation.getLocationName();
                countryLocation = getLocation(stateLocation.getParentId());
                countryName = countryLocation.getLocationName();
            }
            else if(location.getLocationType() == 1){
                stateLocation = getLocation(location.getLocationId());
                System.out.println("State Location: " + stateLocation);
                stateName = stateLocation.getLocationName();
                System.out.println("State Name: " + stateName);
                countryLocation = getLocation(stateLocation.getParentId());
                countryName = countryLocation.getLocationName();
            }
            else if(location.getLocationType() == 0){
                countryLocation = getLocation(location.getLocationId());
                countryName = countryLocation.getLocationName();
            }
        }else {
            countryLocation = getLocationIfValid(author.getAuthorCountryId(), 0);
            stateLocation = getLocationIfValid(author.getAuthorStateId(), 1);
            cityLocation = getLocationIfValid(author.getAuthorCityId(), 2);
            countryName = countryLocation != null ? countryLocation.getLocationName() : null;
            stateName = stateLocation != null ? stateLocation.getLocationName() : null;
            cityName = cityLocation != null ? cityLocation.getLocationName() : null;
        }

        AuthorDTO authorDTO = buildAuthorDTO(author, genderAbv, countryName, stateName, cityName,
                countryLocation != null ? countryLocation.getLocationId() : null, stateLocation != null ? stateLocation.getLocationId() : null,
                cityLocation != null ? cityLocation.getLocationId() : null);

        List<CommunityDTO> communityDTOList = convertCommunitiesToDTOs(author.getAuthorCommunity());
        authorDTO.setAuthorCommunity(communityDTOList);

        if (author.getAuthorType().equals(AuthorType.ADMIN_AUTHOR)) {
            authorDTO.setAuthorLocationAbv(getLocationAbv(authorDTO));
        } else {
            authorDTO.setAuthorLocationAbv(author.getLocationName());
        }

        return authorDTO;
    }

    private LocationDTO getLocationIfValid(Integer locationId, int expectedType) throws LocationNotFoundException {
        if (locationId != null && locationId != 0) {
            LocationDTO location = getLocation(locationId);
            if (location != null && location.getLocationType() == expectedType) {
                return location;
            }
        }
        return null;
    }

    private AuthorDTO buildAuthorDTO(Author author, String genderAbv, String countryName, String stateName, String cityName, Integer countryId, Integer stateId, Integer cityId) {
        return AuthorDTO.builder()
                .authorId(author.getAuthorId())
                .authorName(author.getAuthorName())
                .authorNameHi(author.getAuthorNameHi())
                .authorAge(author.getAuthorAge())
                .authorAvatar(author.getAuthorAvatar())
                .authorGenderId(author.getAuthorGenderId().ordinal())
                .authorGenderName(author.getAuthorGenderName())
                .authorGenderAbv(genderAbv)
                .authorCountryId(countryId != null ? countryId : 0)
                .authorStateId(stateId != null ? stateId : 0)
                .authorCityId(cityId != null ? cityId : 0)
                .authorCityName(cityName)
                .authorCountryName(countryName)
                .userId(author.getUsersId() != null ? author.getUsersId() : null)
                .authorStateName(stateName)
                .authorType(author.getAuthorType())
                .build();
    }

    private List<CommunityDTO> convertCommunitiesToDTOs(List<Community> communities) {
        List<CommunityDTO> communityDTOList = new ArrayList<>();
        for (Community community : communities) {
            CommunityDTO communityDTO = CommunityDTO.builder()
                    .communityId(community.getCommunityId().ordinal())
                    .communityName(community.getCommunityName())
                    .build();
            communityDTOList.add(communityDTO);
        }
        return communityDTOList;
    }
    public static String getGenderAbv(Author author) {
        return switch (author.getAuthorGenderId()) {
            case MALE -> "M";
            case FEMALE -> "F";
            case TRANSGENDER -> "TG";
            case NON_BINARY -> "NB";
            default -> "NA";
        };
    }

    @Override
    public ResponseEntity<Map<String, String>> deleteAuthorProfile(int authorId) {
        Author fetchedAuthor = authorRepository.findById(authorId).orElseThrow(()->new ResourceNotFoundException(ErrorMessage.AUTHOR_NOT_FOUND_ERROR + authorId));
        int storyCount = authorRepository.findStoryCount(authorId);
        int submissionCount = authorRepository.findSubmissionCount(authorId);
        Map<String, String> response = new HashMap<>();
        if(storyCount<=0 && submissionCount<=0) {
            authorRepository.deleteById(authorId);
            response.put(ErrorMessage.MESSAGE_VAR, "Author deleted successfully");
        } else if (submissionCount > 0 && fetchedAuthor.getAuthorType() == AuthorType.SUBMISSION_AUTHOR){
            response.put(ErrorMessage.MESSAGE_VAR, "Author profile is linked to submission. It cannot be deleted.");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }else {
            response.put(ErrorMessage.MESSAGE_VAR, "Unable to delete author");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
        return ResponseEntity.ok().body(response);
    }

    private LocationDTO getLocation(Integer locationId) throws LocationNotFoundException {
        try {
            return locationService.getAnyLocation(locationId);
        } catch (Exception e) {
            throw new LocationNotFoundException("Failed to retrieve location with ID: " + locationId, e);
        }
    }

    private AuthorDTO addStateAndCity(AuthorDTO authorDTO) throws LocationNotFoundException {
        //add other state
        if (authorDTO.getAuthorStateId()!=null) {
            if (authorDTO.getAuthorStateId() == 0 && authorDTO.getAuthorStateName() != null) {
                LocationDTO locationDTO = new LocationDTO();
                locationDTO.setLocationName(authorDTO.getAuthorStateName());
                locationDTO.setLocationType(1);
                locationDTO.setParentId(authorDTO.getAuthorCountryId());
                int locationId = addLocation(locationDTO);
                authorDTO.setAuthorStateId(locationId);
            } else {
                if (authorDTO.getAuthorStateId() != 0)
                    getLocation(authorDTO.getAuthorStateId());
            }
        }
        //add other city
        if (authorDTO.getAuthorCityId()!=null && authorDTO.getAuthorCityId() == 0 && authorDTO.getAuthorCityName() != null) {
                LocationDTO locationDTO = new LocationDTO();
                locationDTO.setLocationName(authorDTO.getAuthorCityName());
                if (authorDTO.getAuthorStateId() != 0) {
                    locationDTO.setLocationType(2);
                } else {
                    locationDTO.setLocationType(3);
                }
                locationDTO.setParentId(authorDTO.getAuthorStateId());
                int locationId = addLocation(locationDTO);
                authorDTO.setAuthorCityId(locationId);
            }
        return authorDTO;
    }

    private Integer addLocation(LocationDTO locationDTO){

        LocationDTO location = locationService.addLocation(locationDTO);

        if (location==null){
            throw new ResourceNotFoundException("Location not Added :"+locationDTO.getLocationName());
        }
        return location.getLocationId();
    }


    private Author authorFromAuthorDTO(AuthorDTO authorDTO){
        Author author = new Author();
        author.setAuthorName(authorDTO.getAuthorName());
        author.setAuthorNameHi(authorDTO.getAuthorNameHi());
        author.setAuthorAvatar(authorDTO.getAuthorAvatar());
        author.setAuthorGenderId(GenderEnum.values()[authorDTO.getAuthorGenderId()]);
        author.setAuthorGenderName(authorDTO.getAuthorGenderName());
        author.setAuthorAge(authorDTO.getAuthorAge());
        author.setAuthorCountryId(authorDTO.getAuthorCountryId());
        author.setAuthorStateId(authorDTO.getAuthorStateId());
        author.setAuthorCityId(authorDTO.getAuthorCityId());
        author.setEmail(null);
        author.setUserMobile(null);
        author.setAuthorType(AuthorType.ADMIN_AUTHOR);
        author.setLocationId(0);
        return author;
    }

    private List<Community> saveAuthorCommunityFromAuthorDTO(AuthorDTO authorDTO,Author author){
        List<Community> savedCommunity = new ArrayList<>();
        for (CommunityDTO communityDTO : authorDTO.getAuthorCommunity()){
            CommunityEnum communityEnum = CommunityEnum.values()[communityDTO.getCommunityId()];
            String communityName;
            if (!communityEnum.equals(CommunityEnum.OTHER)) {
                communityName = communityEnum.name();
            }
            else {
                communityName =communityDTO.getCommunityName();
            }
            Community community = Community.builder().communityId(communityEnum)
                    .communityName(communityName)
                    .author(author).build();
            savedCommunity.add(communityRepository.save(community));
        }
        return savedCommunity;
    }

    private String getLocationAbv(AuthorDTO authorDTO){
        if (authorDTO.getAuthorCityName()!=null)
            return authorDTO.getAuthorCityName();
        else if (authorDTO.getAuthorStateName()!=null)
            return authorDTO.getAuthorStateName();
        else
            return authorDTO.getAuthorCountryName();
    }
    public String getLocationAbv(Author author){
        String locationName;
        if (author.getAuthorCityId()!=null)
            return locationRepository.getLocationName(author.getAuthorCityId()) + ", " + locationRepository.getLocationName(author.getAuthorCountryId());
        locationName = locationRepository.getLocationName(author.getAuthorCountryId());
        if (locationName!=null)
            return locationName;
        else if (author.getLocationId()!=null && author.getLocationId() != 0)
            return locationRepository.getLocationName(author.getLocationId());
        else
            return locationRepository.getLocationName(author.getAuthorStateId());
    }
}
