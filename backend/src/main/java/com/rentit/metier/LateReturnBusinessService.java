package com.rentit.metier;

import com.rentit.modele.entity.Rental;
import com.rentit.exception.ResourceNotFoundException;
import com.rentit.modele.repository.RentalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Couche MÉTIER - pénalité de retard. */
@Service
public class LateReturnBusinessService {

    public record Result(long lateDays, double dailyPenaltyRate, double penaltyAmount,
                         boolean onTime, String message) {}

    private final RentalRepository rentalRepository;

    public LateReturnBusinessService(RentalRepository rentalRepository) {
        this.rentalRepository = rentalRepository;
    }

    @Transactional(readOnly = true)
    public Result calculate(Long rentalId, LocalDate actualReturnDate) {
        Rental rental = rentalRepository.findById(rentalId)
                .orElseThrow(() -> new ResourceNotFoundException("Location introuvable (ID=" + rentalId + ")"));

        long lateDays = Math.max(0, ChronoUnit.DAYS.between(rental.getEndDate(), actualReturnDate));
        double dailyRate = RentalRules.round2(rental.getItem().getDailyPrice() * RentalRules.LATE_PENALTY_MULTIPLIER);
        double penalty = RentalRules.round2(lateDays * dailyRate);
        boolean onTime = lateDays == 0;
        String message = onTime
                ? "Retour effectué dans les délais. Aucune pénalité."
                : String.format("Retard de %d jour(s) détecté. Pénalité appliquée : %.2f € (%.2f €/jour).",
                        lateDays, penalty, dailyRate);
        return new Result(lateDays, dailyRate, penalty, onTime, message);
    }
}
