package com.rentit.metier;

import com.rentit.metier.RentalRules;
import com.rentit.modele.dto.RentalDtos.*;
import com.rentit.modele.entity.Item;
import com.rentit.modele.entity.Rental;
import com.rentit.modele.entity.User;
import com.rentit.exception.BusinessRuleException;
import com.rentit.exception.ConflictException;
import com.rentit.exception.ResourceNotFoundException;
import com.rentit.modele.repository.RentalRepository;
import com.rentit.modele.repository.ReviewRepository;
import com.rentit.service.soap.client.RentItSoapClient;
import com.rentit.service.soap.model.AvailabilitySoapModels.CheckAvailabilityResponse;
import com.rentit.service.soap.model.DepositSoapModels.EvaluateDepositResponse;
import com.rentit.service.soap.model.LateReturnSoapModels.CalculateLateReturnResponse;
import com.rentit.service.soap.model.PricingSoapModels.CalculatePricingResponse;
import com.rentit.service.soap.model.ValidationSoapModels.ValidateRentalResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Service REST RentalService orchestrant les 5 services SOAP
 * (Availability, Validation, Pricing, Deposit, LateReturn).
 */
@Service
public class RentalService {

    private final RentalRepository rentalRepository;
    private final ReviewRepository reviewRepository;
    private final ItemService itemService;
    private final UserService userService;
    private final RentItSoapClient soapClient;

    public RentalService(RentalRepository rentalRepository,
                         ReviewRepository reviewRepository,
                         ItemService itemService,
                         UserService userService,
                         RentItSoapClient soapClient) {
        this.rentalRepository = rentalRepository;
        this.reviewRepository = reviewRepository;
        this.itemService = itemService;
        this.userService = userService;
        this.soapClient = soapClient;
    }

    public RentalPreviewResponse previewRental(Long itemId, String renterEmail, LocalDate startDate, LocalDate endDate) {
        itemService.findEntityById(itemId); // 404 si l'objet n'existe pas
        User renter = renterEmail != null ? userService.findByEmail(renterEmail) : null;
        Long renterId = renter != null ? renter.getId() : -1L;

        CheckAvailabilityResponse avail = soapClient.checkAvailability(itemId, startDate.toString(), endDate.toString());
        ValidateRentalResponse valid = renter != null
                ? soapClient.validateRental(itemId, renterId, startDate.toString(), endDate.toString())
                : defaultAnonValidation(startDate, endDate);
        CalculatePricingResponse pricing = soapClient.calculatePricing(itemId, startDate.toString(), endDate.toString());
        EvaluateDepositResponse deposit = soapClient.evaluateDeposit(itemId, pricing.getDays(), "COMPUTE");

        return new RentalPreviewResponse(
                avail.isAvailable(),
                avail.getMessage(),
                avail.getConflictingPeriods(),
                valid.isValid(),
                valid.getMessage(),
                pricing.getDays(),
                pricing.getDailyPrice(),
                pricing.getSubtotal(),
                pricing.getServiceFee(),
                pricing.getTotalPrice(),
                pricing.getBreakdown(),
                deposit.getDepositAmount(),
                deposit.getDepositStatus(),
                deposit.getRuleApplied()
        );
    }

    @Transactional
    public RentalDto createRental(CreateRentalRequest req, String renterEmail) {
        User renter = userService.findByEmail(renterEmail);
        // Verrou pessimiste sur l'objet : deux demandes simultanées sur la même période sont sérialisées,
        // la seconde voit donc la réservation de la première lors du contrôle de disponibilité.
        Item item = itemService.findEntityForUpdate(req.itemId());

        // 1. Appel SOAP Availability Checking
        CheckAvailabilityResponse avail = soapClient.checkAvailability(
                item.getId(), req.startDate().toString(), req.endDate().toString());
        if (!avail.isAvailable()) {
            throw new ConflictException("Indisponible (SOAP Availability) : " + avail.getMessage());
        }

        // 2. Appel SOAP Rental Validation
        ValidateRentalResponse valid = soapClient.validateRental(
                item.getId(), renter.getId(), req.startDate().toString(), req.endDate().toString());
        if (!valid.isValid()) {
            throw new BusinessRuleException("Validation échouée (SOAP Validation) : " + valid.getMessage());
        }

        // 3. Appel SOAP Rental Pricing
        CalculatePricingResponse pricing = soapClient.calculatePricing(
                item.getId(), req.startDate().toString(), req.endDate().toString());

        // 4. Appel SOAP Deposit Management
        EvaluateDepositResponse deposit = soapClient.evaluateDeposit(item.getId(), pricing.getDays(), "HOLD");

        Rental rental = new Rental();
        rental.setItem(item);
        rental.setRenter(renter);
        rental.setStartDate(req.startDate());
        rental.setEndDate(req.endDate());
        rental.setTotalPrice(pricing.getTotalPrice());
        rental.setDepositAmount(deposit.getDepositAmount());
        rental.setDepositStatus(Rental.DepositStatus.valueOf(deposit.getDepositStatus()));
        rental.setLatePenalty(0.0);
        rental.setStatus(Rental.Status.PENDING);

        Rental saved = rentalRepository.save(rental);
        SoapOrchestrationSummary summary = new SoapOrchestrationSummary(
                avail.getMessage(),
                valid.getMessage(),
                pricing.getBreakdown(),
                deposit.getRuleApplied(),
                null
        );
        return toDto(saved, summary);
    }

    /** Lecture d'une location : réservée au locataire, au propriétaire de l'objet ou à l'ADMIN. */
    public RentalDto getById(Long id, String userEmail) {
        Rental rental = findEntityById(id);
        User user = userService.findByEmail(userEmail);
        boolean allowed = rental.getRenter().getId().equals(user.getId())
                || rental.getItem().getOwner().getId().equals(user.getId())
                || user.getRole() == User.Role.ADMIN;
        if (!allowed) {
            throw new AccessDeniedException("Vous n'avez pas accès à cette location.");
        }
        return toDto(rental, null);
    }

    /**
     * Suppression d'une location TERMINÉE ou ANNULÉE/REFUSÉE uniquement (jamais une location en cours) :
     * le locataire peut supprimer ses demandes annulées/refusées, l'ADMIN peut aussi supprimer les COMPLETED.
     */
    @Transactional
    public void deleteRental(Long id, String userEmail) {
        Rental rental = findEntityById(id);
        User user = userService.findByEmail(userEmail);
        boolean admin = user.getRole() == User.Role.ADMIN;
        boolean renter = rental.getRenter().getId().equals(user.getId());
        if (!admin && !renter) {
            throw new AccessDeniedException("Seul le locataire (ou un administrateur) peut supprimer cette location.");
        }
        boolean closedByRenter = rental.getStatus() == Rental.Status.CANCELLED
                || rental.getStatus() == Rental.Status.REJECTED;
        boolean closedByAdmin = closedByRenter || rental.getStatus() == Rental.Status.COMPLETED;
        if (!(admin ? closedByAdmin : closedByRenter)) {
            throw new ConflictException("Impossible de supprimer une location au statut " + rental.getStatus()
                    + " (annulez-la d'abord, ou attendez sa clôture).");
        }
        rentalRepository.delete(rental);
    }

    public List<RentalDto> getMyRentals(String email) {
        User user = userService.findByEmail(email);
        return rentalRepository.findByRenterIdOrderByCreatedAtDesc(user.getId())
                .stream().map(r -> toDto(r, null)).toList();
    }

    public List<RentalDto> getOwnerRequests(String email) {
        User owner = userService.findByEmail(email);
        return rentalRepository.findByItemOwnerIdOrderByCreatedAtDesc(owner.getId())
                .stream().map(r -> toDto(r, null)).toList();
    }

    public List<LocalDate[]> getBookedRangesForItem(Long itemId) {
        return rentalRepository.findByItemIdAndStatusIn(itemId, RentalRules.BLOCKING_STATUSES)
                .stream()
                .map(r -> new LocalDate[]{r.getStartDate(), r.getEndDate()})
                .toList();
    }

    @Transactional
    public RentalDto acceptRental(Long rentalId, String ownerEmail) {
        Rental rental = findEntityById(rentalId);
        verifyOwner(rental, ownerEmail);
        if (rental.getStatus() != Rental.Status.PENDING) {
            throw new BusinessRuleException("Seule une demande PENDING peut être acceptée.");
        }
        rental.setStatus(Rental.Status.ACCEPTED);
        rental.setDepositStatus(Rental.DepositStatus.HELD);
        return toDto(rentalRepository.save(rental), null);
    }

    @Transactional
    public RentalDto rejectRental(Long rentalId, String ownerEmail) {
        Rental rental = findEntityById(rentalId);
        verifyOwner(rental, ownerEmail);
        if (rental.getStatus() != Rental.Status.PENDING) {
            throw new BusinessRuleException("Seule une demande PENDING peut être refusée.");
        }
        rental.setStatus(Rental.Status.REJECTED);
        rental.setDepositStatus(Rental.DepositStatus.RELEASED);
        return toDto(rentalRepository.save(rental), null);
    }

    @Transactional
    public RentalDto cancelRental(Long rentalId, String renterEmail) {
        Rental rental = findEntityById(rentalId);
        User user = userService.findByEmail(renterEmail);
        if (!rental.getRenter().getId().equals(user.getId())) {
            throw new AccessDeniedException("Vous ne pouvez annuler que vos propres demandes.");
        }
        if (rental.getStatus() != Rental.Status.PENDING && rental.getStatus() != Rental.Status.ACCEPTED) {
            throw new BusinessRuleException("Impossible d'annuler une location au statut : " + rental.getStatus());
        }
        rental.setStatus(Rental.Status.CANCELLED);
        rental.setDepositStatus(Rental.DepositStatus.RELEASED);
        return toDto(rentalRepository.save(rental), null);
    }

    @Transactional
    public RentalDto completeReturn(Long rentalId, LocalDate actualReturnDate, String userEmail) {
        Rental rental = findEntityById(rentalId);
        User user = userService.findByEmail(userEmail);
        boolean isOwner = rental.getItem().getOwner().getId().equals(user.getId());
        boolean isRenter = rental.getRenter().getId().equals(user.getId());
        if (!isOwner && !isRenter && user.getRole() != User.Role.ADMIN) {
            throw new AccessDeniedException("Action non autorisée sur cette location.");
        }
        if (rental.getStatus() != Rental.Status.ACCEPTED && rental.getStatus() != Rental.Status.ACTIVE) {
            throw new BusinessRuleException("Le retour ne peut être enregistré que pour une location ACCEPTED ou ACTIVE.");
        }

        // Appel SOAP Late Return Service
        CalculateLateReturnResponse late = soapClient.calculateLateReturn(rentalId, actualReturnDate.toString());

        // Appel SOAP Deposit Management Service
        String depositAction = late.isOnTime() ? "RELEASE" : "RETAIN";
        EvaluateDepositResponse deposit = soapClient.evaluateDeposit(rental.getItem().getId(), 1, depositAction);

        rental.setActualReturnDate(actualReturnDate);
        rental.setLatePenalty(late.getPenaltyAmount());
        rental.setDepositStatus(Rental.DepositStatus.valueOf(deposit.getDepositStatus()));
        rental.setStatus(Rental.Status.COMPLETED);

        Rental saved = rentalRepository.save(rental);
        SoapOrchestrationSummary summary = new SoapOrchestrationSummary(
                null, null, null, deposit.getRuleApplied(), late.getMessage()
        );
        return toDto(saved, summary);
    }

    public Rental findEntityById(Long id) {
        return rentalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Location introuvable (ID=" + id + ")"));
    }

    private void verifyOwner(Rental rental, String ownerEmail) {
        User owner = userService.findByEmail(ownerEmail);
        if (!rental.getItem().getOwner().getId().equals(owner.getId()) && owner.getRole() != User.Role.ADMIN) {
            throw new AccessDeniedException("Seul le propriétaire de l'objet peut effectuer cette action.");
        }
    }

    private ValidateRentalResponse defaultAnonValidation(LocalDate start, LocalDate end) {
        ValidateRentalResponse v = new ValidateRentalResponse();
        boolean ok = !end.isBefore(start) && !start.isBefore(LocalDate.now());
        v.setValid(ok);
        v.setMessage(ok ? "Dates cohérentes." : "Dates invalides.");
        return v;
    }

    public RentalDto toDto(Rental r, SoapOrchestrationSummary summary) {
        return new RentalDto(
                r.getId(),
                r.getItem().getId(),
                r.getItem().getTitle(),
                r.getItem().getImageUrl(),
                r.getItem().getOwner().getId(),
                r.getItem().getOwner().getFullName(),
                r.getRenter().getId(),
                r.getRenter().getFullName(),
                r.getStartDate(),
                r.getEndDate(),
                r.getActualReturnDate(),
                r.getTotalPrice(),
                r.getDepositAmount(),
                r.getDepositStatus().name(),
                r.getLatePenalty(),
                r.getStatus().name(),
                reviewRepository.existsByRentalId(r.getId()),
                summary
        );
    }
}
