package com.rentit.modele.repository;

import com.rentit.modele.entity.Rental;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;

public interface RentalRepository extends JpaRepository<Rental, Long> {

    List<Rental> findByRenterIdOrderByCreatedAtDesc(Long renterId);

    List<Rental> findByItemOwnerIdOrderByCreatedAtDesc(Long ownerId);

    boolean existsByItemId(Long itemId);

    boolean existsByRenterId(Long renterId);

    boolean existsByItemOwnerId(Long ownerId);

    List<Rental> findByItemIdAndStatusIn(Long itemId, List<Rental.Status> statuses);

    @Query("""
        SELECT r FROM Rental r
        WHERE r.item.id = :itemId
          AND r.status IN :activeStatuses
          AND r.startDate <= :endDate
          AND r.endDate >= :startDate
        """)
    List<Rental> findOverlappingRentals(
            @Param("itemId") Long itemId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("activeStatuses") List<Rental.Status> activeStatuses
    );
}
