package edu.sst.homerepairservicehub.service;

import edu.sst.homerepairservicehub.dto.RepairRequestCreateRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestPatchRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestReplaceRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestResponse;
import edu.sst.homerepairservicehub.entity.CustomerProfile;
import edu.sst.homerepairservicehub.entity.RepairRequest;
import edu.sst.homerepairservicehub.repository.CustomerProfileRepository;
import edu.sst.homerepairservicehub.repository.RepairRequestRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class RepairRequestService {

    private final RepairRequestRepository repairRequestRepository;
    private final CustomerProfileRepository customerProfileRepository;

    public RepairRequestService(
            RepairRequestRepository repairRequestRepository,
            CustomerProfileRepository customerProfileRepository
    ) {
        this.repairRequestRepository = repairRequestRepository;
        this.customerProfileRepository = customerProfileRepository;
    }

    @Transactional
    public RepairRequestResponse create(RepairRequestCreateRequest request) {
        CustomerProfile owner = getExistingOwner(request.getOwnerId());
        RepairRequest listing = new RepairRequest();
        applyFullState(listing, request.getTitle(), request.getDescription(), request.getTags(), owner);
        return RepairRequestResponse.from(repairRequestRepository.save(listing));
    }

    @Transactional(readOnly = true)
    public List<RepairRequestResponse> findAll() {
        return repairRequestRepository.findAll().stream()
                .map(RepairRequestResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public RepairRequestResponse findById(Long id) {
        return RepairRequestResponse.from(getExistingListing(id));
    }

    @Transactional
    public RepairRequestResponse replace(Long id, RepairRequestReplaceRequest request) {
        RepairRequest existing = getExistingListing(id);
        CustomerProfile owner = getExistingOwner(request.getOwnerId());
        applyFullState(existing, request.getTitle(), request.getDescription(), request.getTags(), owner);
        return RepairRequestResponse.from(repairRequestRepository.save(existing));
    }

    @Transactional
    public RepairRequestResponse patch(Long id, RepairRequestPatchRequest request) {
        RepairRequest existing = getExistingListing(id);

        if (request.isTitleProvided()) {
            existing.setTitle(InputSupport.requireNonBlank(request.getTitle(), "title"));
        }
        if (request.isDescriptionProvided()) {
            existing.setDescription(InputSupport.requireNonBlank(request.getDescription(), "description"));
        }
        if (request.isTagsProvided()) {
            existing.setTags(InputSupport.normalizeTags(request.getTags()));
        }
        if (request.isOwnerIdProvided()) {
            if (request.getOwnerId() == null || request.getOwnerId() <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ownerId must be positive and non-null");
            }
            existing.setOwner(getExistingOwner(request.getOwnerId()));
        }

        return RepairRequestResponse.from(repairRequestRepository.save(existing));
    }

    @Transactional(readOnly = true)
    public List<RepairRequestResponse> searchByTag(String tag) {
        String trimmedTag = InputSupport.requireNonBlank(tag, "tag");
        return repairRequestRepository.findDistinctByTag(trimmedTag).stream()
                .map(RepairRequestResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RepairRequestResponse> findByOwnerId(Long ownerId) {
        if (!customerProfileRepository.existsById(ownerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer profile not found: " + ownerId);
        }
        return repairRequestRepository.findByOwner_Id(ownerId).stream()
                .map(RepairRequestResponse::from)
                .toList();
    }

    private void applyFullState(
            RepairRequest listing,
            String title,
            String description,
            List<String> tags,
            CustomerProfile owner
    ) {
        listing.setTitle(InputSupport.requireNonBlank(title, "title"));
        listing.setDescription(InputSupport.requireNonBlank(description, "description"));
        listing.setTags(InputSupport.normalizeTags(tags));
        listing.setOwner(owner);
    }

    private RepairRequest getExistingListing(Long id) {
        return repairRequestRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Repair request not found: " + id
                ));
    }

    private CustomerProfile getExistingOwner(Long ownerId) {
        if (ownerId == null || ownerId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ownerId must be positive and non-null");
        }
        return customerProfileRepository.findById(ownerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Customer profile not found: " + ownerId
                ));
    }
}
