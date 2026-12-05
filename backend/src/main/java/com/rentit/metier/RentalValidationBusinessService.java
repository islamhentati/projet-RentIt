package com.rentit.metier;

import com.rentit.modele.entity.Item;
import com.rentit.modele.repository.ItemRepository;
import com.rentit.modele.repository.RentalRepository;
import com.rentit.modele.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Couche MÉTIER - validation d'une demande de location (règles de gestion). */
@Service
public class RentalValidationBusinessService {

    public record Result(boolean valid, String message, List<String> violations) {}

    private final ItemRepository itemRepository;
    private final UserRepository userRepository;
    private final RentalRepository rentalRepository;

    public RentalValidationBusinessService(ItemRepository itemRepository,
                                           UserRepository userRepository,
                                           RentalRepository rentalRepository) {
        this.itemRepository = itemRepository;
        this.userRepository = userRepository;
        this.rentalRepository = rentalRepository;
    }

    @Transactional(readOnly = true)
    public Result validate(Long itemId, Long renterId, LocalDate start, LocalDate end) {
        List<String> violations = new ArrayList<>();
        Item item = itemRepository.findById(itemId).orElse(null);

        if (item == null) {
            violations.add("Objet introuvable.");
        }
        if (!userRepository.existsById(renterId)) {
            violations.add("Locataire introuvable.");
        }
        if (item != null && item.getOwner().getId().equals(renterId)) {
            violations.add("Un propriétaire ne peut pas louer son propre objet.");
        }
        if (item != null && item.getStatus() != Item.Status.AVAILABLE) {
            violations.add("L'objet n'est pas au statut AVAILABLE.");
        }
        if (end.isBefore(start)) {
            violations.add("La date de fin doit être postérieure ou égale à la date de début.");
        }
        if (start.isBefore(LocalDate.now())) {
            violations.add("La date de début ne peut pas être dans le passé.");
        }
        if (item != null && !end.isBefore(start)
                && !rentalRepository.findOverlappingRentals(
                        item.getId(), start, end, RentalRules.BLOCKING_STATUSES).isEmpty()) {
            violations.add("Conflit de réservation détecté sur cette période.");
        }

        boolean valid = violations.isEmpty();
        String message = valid ? "Demande de location validée avec succès." : String.join(" | ", violations);
        return new Result(valid, message, violations);
    }
}
