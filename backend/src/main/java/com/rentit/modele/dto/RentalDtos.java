package com.rentit.modele.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;

public class RentalDtos {

    public record CreateRentalRequest(
            @NotNull Long itemId,
            @NotNull LocalDate startDate,
            @NotNull LocalDate endDate
    ) {}

    public record ReturnRentalRequest(
            @NotNull LocalDate actualReturnDate
    ) {}

    public record RentalPreviewResponse(
            boolean available,
            String availabilityMessage,
            List<String> conflictingPeriods,
            boolean valid,
            String validationMessage,
            long days,
            double dailyPrice,
            double subtotal,
            double serviceFee,
            double totalPrice,
            String pricingBreakdown,
            double depositAmount,
            String depositStatus,
            String depositRule
    ) {}

    public record RentalDto(
            Long id,
            Long itemId,
            String itemTitle,
            String itemImageUrl,
            Long ownerId,
            String ownerName,
            Long renterId,
            String renterName,
            LocalDate startDate,
            LocalDate endDate,
            LocalDate actualReturnDate,
            Double totalPrice,
            Double depositAmount,
            String depositStatus,
            Double latePenalty,
            String status,
            boolean reviewed,
            SoapOrchestrationSummary soapSummary
    ) {}

    public record SoapOrchestrationSummary(
            String availabilityMessage,
            String validationMessage,
            String pricingBreakdown,
            String depositRule,
            String lateReturnMessage
    ) {}

    public record CreateReviewRequest(
            @NotNull Long rentalId,
            @NotNull @Min(1) @Max(5) Integer rating,
            @Size(max = 1000) String comment
    ) {}

    public record UpdateReviewRequest(
            @NotNull @Min(1) @Max(5) Integer rating,
            @Size(max = 1000) String comment
    ) {}

    public record ReviewDto(
            Long id,
            Long rentalId,
            Long reviewerId,
            String reviewerName,
            Long reviewedUserId,
            Long itemId,
            String itemTitle,
            Integer rating,
            String comment,
            String createdAt
    ) {}
}
