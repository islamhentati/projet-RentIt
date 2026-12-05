package com.rentit.metier;

import com.rentit.modele.entity.Item;
import com.rentit.exception.ResourceNotFoundException;
import com.rentit.modele.repository.ItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/** Couche MÉTIER - calcul du prix d'une location. */
@Service
public class PricingBusinessService {

    public record Result(long days, double dailyPrice, double subtotal, double serviceFee,
                         double totalPrice, String breakdown) {}

    private final ItemRepository itemRepository;

    public PricingBusinessService(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    @Transactional(readOnly = true)
    public Result calculate(Long itemId, LocalDate start, LocalDate end) {
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Objet introuvable (ID=" + itemId + ")"));
        long days = RentalRules.billableDays(start, end);
        double dailyPrice = item.getDailyPrice();
        double subtotal = RentalRules.round2(days * dailyPrice);
        double serviceFee = RentalRules.round2(subtotal * RentalRules.SERVICE_FEE_RATE);
        double total = RentalRules.round2(subtotal + serviceFee);
        String breakdown = String.format(
                "%d jour(s) × %.2f € = %.2f € + %.2f € frais de service (%d%%) = %.2f €",
                days, dailyPrice, subtotal, serviceFee, Math.round(RentalRules.SERVICE_FEE_RATE * 100), total);
        return new Result(days, dailyPrice, subtotal, serviceFee, total, breakdown);
    }
}
