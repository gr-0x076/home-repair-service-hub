package edu.sst.homerepairservicehub.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Partial-update DTO for CustomerProfile.
 * Omitted fields keep their current value; explicit null on required fields
 * (name, email, description) returns 400 Bad Request; explicit null or [] on tags clears tags.
 */
public class CustomerProfilePatchRequest {

    @Size(max = 120, message = "Customer name must not exceed 120 characters")
    private String name;
    private boolean nameProvided;

    @Email(message = "Contact email must be valid")
    @Size(max = 255, message = "Contact email must not exceed 255 characters")
    private String email;
    private boolean emailProvided;

    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    private String description;
    private boolean descriptionProvided;

    private List<String> tags;
    private boolean tagsProvided;

    public CustomerProfilePatchRequest() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        this.nameProvided = true;
    }

    @JsonIgnore
    public boolean isNameProvided() {
        return nameProvided;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
        this.emailProvided = true;
    }

    @JsonIgnore
    public boolean isEmailProvided() {
        return emailProvided;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        this.descriptionProvided = true;
    }

    @JsonIgnore
    public boolean isDescriptionProvided() {
        return descriptionProvided;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
        this.tagsProvided = true;
    }

    @JsonIgnore
    public boolean isTagsProvided() {
        return tagsProvided;
    }
}
