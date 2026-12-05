package com.rentit.service.rest;

import com.rentit.modele.dto.RentalDtos.*;
import com.rentit.metier.RentalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/rentals")
@Tag(name = "Rental Service", description = "Orchestration des locations (REST + 5 Services SOAP)")
public class RentalController {

    private final RentalService rentalService;

    public RentalController(RentalService rentalService) {
        this.rentalService = rentalService;
    }

    @GetMapping("/preview")
    @Operation(summary = "Prévisualiser disponibilité, validation, prix et caution via les services SOAP")
    public RentalPreviewResponse preview(
            @RequestParam Long itemId,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate,
            Authentication auth) {
        String email = auth != null ? auth.getName() : null;
        return rentalService.previewRental(itemId, email, startDate, endDate);
    }

    @GetMapping("/item/{itemId}/booked")
    @Operation(summary = "Consulter les périodes déjà réservées d'un objet")
    public List<LocalDate[]> getBookedRanges(@PathVariable Long itemId) {
        return rentalService.getBookedRangesForItem(itemId);
    }

    @PostMapping
    @Operation(summary = "Créer une demande de location (orchestre Availability, Validation, Pricing, Deposit SOAP)")
    public ResponseEntity<RentalDto> create(@Valid @RequestBody CreateRentalRequest req, Authentication auth) {
        RentalDto created = rentalService.createRental(req, auth.getName());
        return ResponseEntity.created(URI.create("/api/rentals/" + created.id())).body(created);
    }

    @GetMapping("/mine")
    @Operation(summary = "Consulter mes locations (en tant que locataire)")
    public List<RentalDto> getMyRentals(Authentication auth) {
        return rentalService.getMyRentals(auth.getName());
    }

    @GetMapping("/owner-requests")
    @Operation(summary = "Consulter les demandes reçues sur mes objets (en tant que propriétaire)")
    public List<RentalDto> getOwnerRequests(Authentication auth) {
        return rentalService.getOwnerRequests(auth.getName());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter une location (locataire, propriétaire ou ADMIN)")
    public RentalDto getById(@PathVariable Long id, Authentication auth) {
        return rentalService.getById(id, auth.getName());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer une location annulée/refusée (ou terminée pour l'ADMIN)")
    public ResponseEntity<Void> delete(@PathVariable Long id, Authentication auth) {
        rentalService.deleteRental(id, auth.getName());
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/accept")
    @Operation(summary = "Accepter une demande de location")
    public RentalDto accept(@PathVariable Long id, Authentication auth) {
        return rentalService.acceptRental(id, auth.getName());
    }

    @PutMapping("/{id}/reject")
    @Operation(summary = "Refuser une demande de location")
    public RentalDto reject(@PathVariable Long id, Authentication auth) {
        return rentalService.rejectRental(id, auth.getName());
    }

    @PutMapping("/{id}/cancel")
    @Operation(summary = "Annuler ma demande de location")
    public RentalDto cancel(@PathVariable Long id, Authentication auth) {
        return rentalService.cancelRental(id, auth.getName());
    }

    @PutMapping("/{id}/return")
    @Operation(summary = "Enregistrer le retour (appelle Late Return SOAP + Deposit SOAP)")
    public RentalDto completeReturn(
            @PathVariable Long id,
            @Valid @RequestBody ReturnRentalRequest req,
            Authentication auth) {
        return rentalService.completeReturn(id, req.actualReturnDate(), auth.getName());
    }
}
