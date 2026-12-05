package com.rentit.modele.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class ItemDtos {

    public record ItemRequest(
            @NotBlank @Size(max = 150) String title,
            @NotBlank @Size(max = 5000) String description,
            @NotNull @Positive Double dailyPrice,
            @NotNull @Positive Double depositAmount,
            @NotBlank @Size(max = 120) String location,
            @NotBlank @Size(max = 500) String imageUrl,
            @NotNull Long categoryId,
            @Pattern(regexp = "(?i)(AVAILABLE|UNAVAILABLE|MAINTENANCE)?",
                     message = "doit valoir AVAILABLE, UNAVAILABLE ou MAINTENANCE") String status
    ) {}

    public record ItemDto(
            Long id,
            String title,
            String description,
            Double dailyPrice,
            Double depositAmount,
            String location,
            String imageUrl,
            String status,
            Long ownerId,
            String ownerName,
            Long categoryId,
            String categoryName,
            Double averageRating,
            Long reviewCount
    ) {}
}
