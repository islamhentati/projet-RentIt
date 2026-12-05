package com.rentit.modele.repository;

import com.rentit.modele.entity.Item;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface ItemRepository extends JpaRepository<Item, Long> {

    List<Item> findByOwnerIdOrderByCreatedAtDesc(Long ownerId);

    boolean existsByCategoryId(Long categoryId);

    /** Verrou pessimiste sur la ligne de l'objet : sérialise les réservations concurrentes (anti double réservation). */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT i FROM Item i WHERE i.id = :id")
    Optional<Item> findByIdForUpdate(@Param("id") Long id);

    @Query("""
        SELECT i FROM Item i
        WHERE (:query IS NULL OR LOWER(i.title) LIKE LOWER(CONCAT('%', :query, '%'))
               OR LOWER(i.description) LIKE LOWER(CONCAT('%', :query, '%')))
          AND (:location IS NULL OR LOWER(i.location) LIKE LOWER(CONCAT('%', :location, '%')))
          AND (:categoryId IS NULL OR i.category.id = :categoryId)
          AND (:minPrice IS NULL OR i.dailyPrice >= :minPrice)
          AND (:maxPrice IS NULL OR i.dailyPrice <= :maxPrice)
          AND (:status IS NULL OR i.status = :status)
        ORDER BY i.createdAt DESC
        """)
    List<Item> searchItems(
            @Param("query") String query,
            @Param("location") String location,
            @Param("categoryId") Long categoryId,
            @Param("minPrice") Double minPrice,
            @Param("maxPrice") Double maxPrice,
            @Param("status") Item.Status status
    );
}
