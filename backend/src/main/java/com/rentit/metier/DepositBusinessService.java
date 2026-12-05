package com.rentit.metier;

import com.rentit.modele.entity.Item;
import com.rentit.exception.BusinessRuleException;
import com.rentit.exception.ResourceNotFoundException;
import com.rentit.modele.repository.ItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Couche MÉTIER - gestion de la caution (montant et statut). */
@Service
public class DepositBusinessService {

    public record Result(double depositAmount, String depositStatus, String ruleApplied) {}

    private final ItemRepository itemRepository;

    public DepositBusinessService(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    /**
     * @param action COMPUTE (simple calcul), HOLD (bloquer), RELEASE (restituer), RETAIN (retenir)
     */
    @Transactional(readOnly = true)
    public Result evaluate(Long itemId, long days, String action) {
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Objet introuvable (ID=" + itemId + ")"));

        double deposit = item.getDepositAmount();
        String rule = "Caution standard définie par le propriétaire";
        if (days >= RentalRules.LONG_RENTAL_THRESHOLD_DAYS) {
            deposit = RentalRules.round2(deposit * RentalRules.LONG_RENTAL_DEPOSIT_MULTIPLIER);
            rule = "Majoration +15% pour location longue durée (>= 7 jours)";
        }

        String status = switch (action == null ? "COMPUTE" : action.toUpperCase()) {
            case "COMPUTE" -> "PENDING";
            case "HOLD" -> "HELD";
            case "RELEASE" -> "RELEASED";
            case "RETAIN" -> "RETAINED";
            default -> throw new BusinessRuleException(
                    "Action de caution inconnue : '" + action + "' (attendu : COMPUTE, HOLD, RELEASE, RETAIN).");
        };
        return new Result(deposit, status, rule);
    }
}
