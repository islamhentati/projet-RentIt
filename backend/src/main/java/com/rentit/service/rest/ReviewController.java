package com.rentit.service.rest;

import com.rentit.modele.dto.RentalDtos.CreateReviewRequest;
import com.rentit.modele.dto.RentalDtos.ReviewDto;
import com.rentit.modele.dto.RentalDtos.UpdateReviewRequest;
import com.rentit.metier.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@Tag(name = "Review Service", description = "Gestion des avis et évaluations")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping
    @Operation(summary = "Laisser un avis après une location terminée")
    public ResponseEntity<ReviewDto> create(@Valid @RequestBody CreateReviewRequest req, Authentication auth) {
        ReviewDto created = reviewService.createReview(req, auth.getName());
        return ResponseEntity.created(URI.create("/api/reviews/" + created.id())).body(created);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un avis")
    public ReviewDto getById(@PathVariable Long id) {
        return reviewService.getById(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier mon avis")
    public ReviewDto update(@PathVariable Long id, @Valid @RequestBody UpdateReviewRequest req, Authentication auth) {
        return reviewService.updateReview(id, req, auth.getName());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer mon avis")
    public ResponseEntity<Void> delete(@PathVariable Long id, Authentication auth) {
        reviewService.deleteReview(id, auth.getName());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/item/{itemId}")
    @Operation(summary = "Consulter les avis d'un objet")
    public List<ReviewDto> getByItem(@PathVariable Long itemId) {
        return reviewService.getByItem(itemId);
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Consulter les avis reçus par un utilisateur")
    public List<ReviewDto> getByUser(@PathVariable Long userId) {
        return reviewService.getByUser(userId);
    }
}
