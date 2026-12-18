package edu.sst.homerepairservicehub.service;

import edu.sst.homerepairservicehub.dto.CustomerProfileCreateRequest;
import edu.sst.homerepairservicehub.dto.CustomerProfilePatchRequest;
import edu.sst.homerepairservicehub.dto.CustomerProfileReplaceRequest;
import edu.sst.homerepairservicehub.dto.CustomerProfileResponse;
import edu.sst.homerepairservicehub.entity.CustomerProfile;
import edu.sst.homerepairservicehub.repository.CustomerProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CustomerProfileService {

    private final CustomerProfileRepository profileRepository;

    public CustomerProfileService(CustomerProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    @Transactional
    public CustomerProfileResponse create(CustomerProfileCreateRequest request) {
        String email = InputSupport.requireNonBlank(request.getEmail(), "email");
        ensureEmailAvailable(email, null);

        CustomerProfile profile = new CustomerProfile();
        applyFullState(profile, request.getName(), email, request.getDescription(), request.getTags());
        return CustomerProfileResponse.from(profileRepository.save(profile));
    }

    @Transactional(readOnly = true)
    public List<CustomerProfileResponse> findAll() {
        return profileRepository.findAll().stream()
                .map(CustomerProfileResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public CustomerProfileResponse findById(Long id) {
        return CustomerProfileResponse.from(getExistingProfile(id));
    }

    @Transactional
    public CustomerProfileResponse replace(Long id, CustomerProfileReplaceRequest request) {
        CustomerProfile existing = getExistingProfile(id);
        String email = InputSupport.requireNonBlank(request.getEmail(), "email");
        ensureEmailAvailable(email, id);

        applyFullState(existing, request.getName(), email, request.getDescription(), request.getTags());
        return CustomerProfileResponse.from(profileRepository.save(existing));
    }

    @Transactional
    public CustomerProfileResponse patch(Long id, CustomerProfilePatchRequest request) {
        CustomerProfile existing = getExistingProfile(id);

        if (request.isNameProvided()) {
            existing.setName(InputSupport.requireNonBlank(request.getName(), "name"));
        }
        if (request.isEmailProvided()) {
            String newEmail = InputSupport.requireNonBlank(request.getEmail(), "email");
            ensureEmailAvailable(newEmail, id);
            existing.setEmail(newEmail);
        }
        if (request.isDescriptionProvided()) {
            existing.setDescription(InputSupport.requireNonBlank(request.getDescription(), "description"));
        }
        if (request.isTagsProvided()) {
            existing.setTags(InputSupport.normalizeTags(request.getTags()));
        }

        return CustomerProfileResponse.from(profileRepository.save(existing));
    }

    @Transactional(readOnly = true)
    public List<CustomerProfileResponse> searchByTag(String tag) {
        String trimmedTag = InputSupport.requireNonBlank(tag, "tag");
        return profileRepository.findDistinctByTag(trimmedTag).stream()
                .map(CustomerProfileResponse::from)
                .toList();
    }

    private void applyFullState(
            CustomerProfile profile,
            String name,
            String email,
            String description,
            List<String> tags
    ) {
        profile.setName(InputSupport.requireNonBlank(name, "name"));
        profile.setEmail(email);
        profile.setDescription(InputSupport.requireNonBlank(description, "description"));
        profile.setTags(InputSupport.normalizeTags(tags));
    }

    private CustomerProfile getExistingProfile(Long id) {
        return profileRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Customer profile not found: " + id
                ));
    }

    private void ensureEmailAvailable(String email, Long excludeProfileId) {
        profileRepository.findByEmailIgnoreCase(email).ifPresent(existing -> {
            if (excludeProfileId == null || !existing.getId().equals(excludeProfileId)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "A customer profile with this email already exists"
                );
            }
        });
    }
}
