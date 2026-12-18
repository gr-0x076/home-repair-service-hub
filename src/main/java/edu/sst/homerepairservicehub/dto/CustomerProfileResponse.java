package edu.sst.homerepairservicehub.dto;

import edu.sst.homerepairservicehub.entity.CustomerProfile;

import java.util.List;

public class CustomerProfileResponse {

    private Long id;
    private String name;
    private String email;
    private String description;
    private List<String> tags;

    public CustomerProfileResponse() {
    }

    public CustomerProfileResponse(Long id, String name, String email, String description, List<String> tags) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.description = description;
        this.tags = tags;
    }

    public static CustomerProfileResponse from(CustomerProfile profile) {
        return new CustomerProfileResponse(
                profile.getId(),
                profile.getName(),
                profile.getEmail(),
                profile.getDescription(),
                List.copyOf(profile.getTags())
        );
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getDescription() {
        return description;
    }

    public List<String> getTags() {
        return tags;
    }
}
