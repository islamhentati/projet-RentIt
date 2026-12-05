package com.rentit.metier;

import com.rentit.modele.dto.RentalDtos.CreateReviewRequest;
import com.rentit.modele.dto.RentalDtos.ReviewDto;
import com.rentit.modele.dto.RentalDtos.UpdateReviewRequest;
import com.rentit.modele.entity.Rental;
import com.rentit.modele.entity.Review;
import com.rentit.modele.entity.User;
import com.rentit.exception.BusinessRuleException;
import com.rentit.exception.ConflictException;
import com.rentit.exception.ResourceNotFoundException;
import com.rentit.modele.repository.ReviewRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final RentalService rentalService;
    private final UserService userService;

    public ReviewService(ReviewRepository reviewRepository,
                         RentalService rentalService,
                         UserService userService) {
        this.reviewRepository = reviewRepository;
        this.rentalService = rentalService;
        this.userService = userService;
    }

    @Transactional
    public ReviewDto createReview(CreateReviewRequest req, String reviewerEmail) {
        User reviewer = userService.findByEmail(reviewerEmail);
        Rental rental = rentalService.findEntityById(req.rentalId());

        if (!rental.getRenter().getId().equals(reviewer.getId())) {
            throw new AccessDeniedException("Seul le locataire peut laisser un avis pour cette location.");
        }
        if (rental.getStatus() != Rental.Status.COMPLETED) {
            throw new BusinessRuleException("Un avis ne peut être déposé qu'après une location terminée (COMPLETED).");
        }
        if (reviewRepository.existsByRentalId(rental.getId())) {
            throw new ConflictException("Un avis a déjà été déposé pour cette location.");
        }

        Review review = new Review();
        review.setRental(rental);
        review.setReviewer(reviewer);
        review.setReviewedUser(rental.getItem().getOwner());
        review.setItem(rental.getItem());
        review.setRating(req.rating());
        review.setComment(req.comment());

        return toDto(reviewRepository.save(review));
    }

    public ReviewDto getById(Long id) {
        return toDto(findEntityById(id));
    }

    /** Modification d'un avis : réservée à son auteur (ou à l'ADMIN). */
    @Transactional
    public ReviewDto updateReview(Long id, UpdateReviewRequest req, String userEmail) {
        Review review = findEntityById(id);
        verifyAuthorOrAdmin(review, userService.findByEmail(userEmail), "modifier");
        review.setRating(req.rating());
        review.setComment(req.comment());
        return toDto(reviewRepository.save(review));
    }

    /** Suppression d'un avis : réservée à son auteur (ou à l'ADMIN). */
    @Transactional
    public void deleteReview(Long id, String userEmail) {
        Review review = findEntityById(id);
        verifyAuthorOrAdmin(review, userService.findByEmail(userEmail), "supprimer");
        reviewRepository.delete(review);
    }

    private Review findEntityById(Long id) {
        return reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Avis introuvable (ID=" + id + ")"));
    }

    private void verifyAuthorOrAdmin(Review review, User user, String verb) {
        if (!review.getReviewer().getId().equals(user.getId()) && user.getRole() != User.Role.ADMIN) {
            throw new AccessDeniedException("Seul l'auteur de l'avis peut le " + verb + ".");
        }
    }

    public List<ReviewDto> getByItem(Long itemId) {
        return reviewRepository.findByItemIdOrderByCreatedAtDesc(itemId)
                .stream().map(this::toDto).toList();
    }

    public List<ReviewDto> getByUser(Long userId) {
        return reviewRepository.findByReviewedUserIdOrderByCreatedAtDesc(userId)
                .stream().map(this::toDto).toList();
    }

    private ReviewDto toDto(Review r) {
        return new ReviewDto(
                r.getId(),
                r.getRental().getId(),
                r.getReviewer().getId(),
                r.getReviewer().getFullName(),
                r.getReviewedUser().getId(),
                r.getItem().getId(),
                r.getItem().getTitle(),
                r.getRating(),
                r.getComment(),
                r.getCreatedAt().toString()
        );
    }
}
