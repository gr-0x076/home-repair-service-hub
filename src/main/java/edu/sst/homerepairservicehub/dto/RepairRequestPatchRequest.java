package edu.sst.homerepairservicehub.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Partial-update DTO for RepairRequest.
 * Omitted fields keep their current value; explicit null on required fields
 * (title, description, ownerId) returns 400 Bad Request; explicit null or [] on tags clears tags.
 */
public class RepairRequestPatchRequest {

    @Size(max = 150, message = "Title must not exceed 150 characters")
    private String title;
    private boolean titleProvided;

    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;
    private boolean descriptionProvided;

    private List<String> tags;
    private boolean tagsProvided;

    @Positive(message = "Owner ID must be positive")
    private Long ownerId;
    private boolean ownerIdProvided;

    public RepairRequestPatchRequest() {
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
        this.titleProvided = true;
    }

    @JsonIgnore
    public boolean isTitleProvided() {
        return titleProvided;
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

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
        this.ownerIdProvided = true;
    }

    @JsonIgnore
    public boolean isOwnerIdProvided() {
        return ownerIdProvided;
    }
}
