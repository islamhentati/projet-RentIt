package com.rentit.metier;

import com.rentit.modele.entity.Item;
import com.rentit.modele.entity.Rental;
import com.rentit.modele.repository.ItemRepository;
import com.rentit.modele.repository.RentalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/** Couche MÉTIER - disponibilité d'un objet sur une période. */
@Service
public class AvailabilityBusinessService {

    public record Result(boolean available, String message, List<String> conflictingPeriods) {}

    private final ItemRepository itemRepository;
    private final RentalRepository rentalRepository;

    public AvailabilityBusinessService(ItemRepository itemRepository, RentalRepository rentalRepository) {
        this.itemRepository = itemRepository;
        this.rentalRepository = rentalRepository;
    }

    @Transactional(readOnly = true)
    public Result check(Long itemId, LocalDate start, LocalDate end) {
        Item item = itemRepository.findById(itemId).orElse(null);
        if (item == null) {
            return new Result(false, "Objet introuvable (ID=" + itemId + ").", List.of());
        }
        if (end.isBefore(start)) {
            return new Result(false, "La date de fin doit être postérieure ou égale à la date de début.", List.of());
        }
        if (item.getStatus() != Item.Status.AVAILABLE) {
            return new Result(false,
                    "L'objet n'est pas disponible actuellement (statut: " + item.getStatus() + ").", List.of());
        }
        List<Rental> conflicts = rentalRepository.findOverlappingRentals(
                item.getId(), start, end, RentalRules.BLOCKING_STATUSES);
        if (!conflicts.isEmpty()) {
            List<String> periods = conflicts.stream()
                    .map(c -> c.getStartDate() + " -> " + c.getEndDate())
                    .toList();
            return new Result(false, "Période indisponible : des réservations chevauchent ces dates.", periods);
        }
        return new Result(true, "Objet disponible pour la période demandée.", List.of());
    }
}
