package edu.sst.homerepairservicehub.dto;

import edu.sst.homerepairservicehub.entity.RepairRequest;

import java.util.List;

public class RepairRequestResponse {

    private Long id;
    private String title;
    private String description;
    private List<String> tags;
    private Long ownerId;
    private String ownerName;

    public RepairRequestResponse() {
    }

    public RepairRequestResponse(
            Long id,
            String title,
            String description,
            List<String> tags,
            Long ownerId,
            String ownerName
    ) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.tags = tags;
        this.ownerId = ownerId;
        this.ownerName = ownerName;
    }

    public static RepairRequestResponse from(RepairRequest request) {
        return new RepairRequestResponse(
                request.getId(),
                request.getTitle(),
                request.getDescription(),
                List.copyOf(request.getTags()),
                request.getOwner().getId(),
                request.getOwner().getName()
        );
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public List<String> getTags() {
        return tags;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public String getOwnerName() {
        return ownerName;
    }
}
