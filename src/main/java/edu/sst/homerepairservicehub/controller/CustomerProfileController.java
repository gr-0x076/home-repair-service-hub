package edu.sst.homerepairservicehub.controller;

import edu.sst.homerepairservicehub.dto.CustomerProfileCreateRequest;
import edu.sst.homerepairservicehub.dto.CustomerProfilePatchRequest;
import edu.sst.homerepairservicehub.dto.CustomerProfileReplaceRequest;
import edu.sst.homerepairservicehub.dto.CustomerProfileResponse;
import edu.sst.homerepairservicehub.service.CustomerProfileService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/profiles")
public class CustomerProfileController {

    private final CustomerProfileService customerProfileService;

    public CustomerProfileController(CustomerProfileService customerProfileService) {
        this.customerProfileService = customerProfileService;
    }

    @PostMapping
    public ResponseEntity<CustomerProfileResponse> create(@Valid @RequestBody CustomerProfileCreateRequest request) {
        CustomerProfileResponse created = customerProfileService.create(request);
        return ResponseEntity.created(URI.create("/api/profiles/" + created.getId())).body(created);
    }

    @GetMapping
    public List<CustomerProfileResponse> findAll() {
        return customerProfileService.findAll();
    }

    @GetMapping("/{id}")
    public CustomerProfileResponse findById(@PathVariable Long id) {
        return customerProfileService.findById(id);
    }

    @PutMapping("/{id}")
    public CustomerProfileResponse replace(
            @PathVariable Long id,
            @Valid @RequestBody CustomerProfileReplaceRequest request
    ) {
        return customerProfileService.replace(id, request);
    }

    @PatchMapping("/{id}")
    public CustomerProfileResponse patch(
            @PathVariable Long id,
            @Valid @RequestBody CustomerProfilePatchRequest request
    ) {
        return customerProfileService.patch(id, request);
    }

    @GetMapping("/search")
    public List<CustomerProfileResponse> searchByTag(@RequestParam String tag) {
        return customerProfileService.searchByTag(tag);
    }
}
