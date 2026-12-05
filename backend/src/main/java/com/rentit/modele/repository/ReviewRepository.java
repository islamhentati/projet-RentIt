package com.rentit.modele.repository;

import com.rentit.modele.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByItemIdOrderByCreatedAtDesc(Long itemId);

    List<Review> findByReviewedUserIdOrderByCreatedAtDesc(Long userId);

    boolean existsByRentalId(Long rentalId);

    @Query("SELECT COALESCE(AVG(r.rating), 0.0) FROM Review r WHERE r.item.id = :itemId")
    Double findAverageRatingByItemId(@Param("itemId") Long itemId);

    @Query("SELECT COUNT(r) FROM Review r WHERE r.item.id = :itemId")
    Long countByItemId(@Param("itemId") Long itemId);

    @Query("SELECT COALESCE(AVG(r.rating), 0.0) FROM Review r WHERE r.reviewedUser.id = :userId")
    Double findAverageRatingByUserId(@Param("userId") Long userId);
}
