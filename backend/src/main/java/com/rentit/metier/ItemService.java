package com.rentit.metier;

import com.rentit.modele.dto.ItemDtos.*;
import com.rentit.modele.entity.Category;
import com.rentit.modele.entity.Item;
import com.rentit.modele.entity.User;
import com.rentit.exception.BusinessRuleException;
import com.rentit.exception.ConflictException;
import com.rentit.exception.ResourceNotFoundException;
import com.rentit.modele.repository.CategoryRepository;
import com.rentit.modele.repository.ItemRepository;
import com.rentit.modele.repository.RentalRepository;
import com.rentit.modele.repository.ReviewRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ItemService {

    private final ItemRepository itemRepository;
    private final CategoryRepository categoryRepository;
    private final ReviewRepository reviewRepository;
    private final RentalRepository rentalRepository;
    private final UserService userService;

    public ItemService(ItemRepository itemRepository,
                       CategoryRepository categoryRepository,
                       ReviewRepository reviewRepository,
                       RentalRepository rentalRepository,
                       UserService userService) {
        this.itemRepository = itemRepository;
        this.categoryRepository = categoryRepository;
        this.reviewRepository = reviewRepository;
        this.rentalRepository = rentalRepository;
        this.userService = userService;
    }

    public List<ItemDto> search(String query, String location, Long categoryId,
                                Double minPrice, Double maxPrice, Boolean onlyAvailable) {
        String cleanQuery = (query != null && !query.isBlank()) ? query.trim() : null;
        String cleanLoc = (location != null && !location.isBlank()) ? location.trim() : null;
        Item.Status status = Boolean.TRUE.equals(onlyAvailable) ? Item.Status.AVAILABLE : null;

        return itemRepository.searchItems(cleanQuery, cleanLoc, categoryId, minPrice, maxPrice, status)
                .stream().map(this::toDto).toList();
    }

    public ItemDto findById(Long id) {
        return toDto(findEntityById(id));
    }

    public Item findEntityById(Long id) {
        return itemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Objet introuvable (ID=" + id + ")"));
    }

    /** Charge l'objet avec un verrou d'écriture (utilisé lors d'une réservation pour éviter le double booking). */
    public Item findEntityForUpdate(Long id) {
        return itemRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Objet introuvable (ID=" + id + ")"));
    }

    public List<ItemDto> findByOwnerEmail(String email) {
        User owner = userService.findByEmail(email);
        return itemRepository.findByOwnerIdOrderByCreatedAtDesc(owner.getId())
                .stream().map(this::toDto).toList();
    }

    @Transactional
    public ItemDto create(ItemRequest req, String ownerEmail) {
        User owner = userService.findByEmail(ownerEmail);
        Category category = categoryRepository.findById(req.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Catégorie introuvable : " + req.categoryId()));

        Item item = new Item();
        item.setTitle(req.title());
        item.setDescription(req.description());
        item.setDailyPrice(req.dailyPrice());
        item.setDepositAmount(req.depositAmount());
        item.setLocation(req.location());
        item.setImageUrl(req.imageUrl());
        item.setOwner(owner);
        item.setCategory(category);
        item.setStatus(Item.Status.AVAILABLE);
        return toDto(itemRepository.save(item));
    }

    @Transactional
    public ItemDto update(Long id, ItemRequest req, String userEmail) {
        Item existing = findEntityById(id);
        User currentUser = userService.findByEmail(userEmail);
        if (!existing.getOwner().getId().equals(currentUser.getId()) && currentUser.getRole() != User.Role.ADMIN) {
            throw new AccessDeniedException("Vous n'êtes pas autorisé à modifier cet objet.");
        }
        Category category = categoryRepository.findById(req.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Catégorie introuvable : " + req.categoryId()));

        existing.setTitle(req.title());
        existing.setDescription(req.description());
        existing.setDailyPrice(req.dailyPrice());
        existing.setDepositAmount(req.depositAmount());
        existing.setLocation(req.location());
        existing.setImageUrl(req.imageUrl());
        existing.setCategory(category);
        if (req.status() != null && !req.status().isBlank()) {
            try {
                existing.setStatus(Item.Status.valueOf(req.status().trim().toUpperCase()));
            } catch (IllegalArgumentException e) {
                throw new BusinessRuleException("Statut inconnu : " + req.status());
            }
        }
        return toDto(itemRepository.save(existing));
    }

    @Transactional
    public void delete(Long id, String userEmail) {
        Item existing = findEntityById(id);
        User currentUser = userService.findByEmail(userEmail);
        if (!existing.getOwner().getId().equals(currentUser.getId()) && currentUser.getRole() != User.Role.ADMIN) {
            throw new AccessDeniedException("Vous n'êtes pas autorisé à supprimer cet objet.");
        }
        // Cohérence : on ne supprime pas un objet qui a un historique de locations (traçabilité des
        // paiements, cautions et avis). Le propriétaire peut le passer en UNAVAILABLE à la place.
        if (rentalRepository.existsByItemId(id)) {
            throw new ConflictException("Suppression impossible : cet objet est lié à des locations. "
                    + "Passez son statut à UNAVAILABLE pour le retirer du catalogue.");
        }
        itemRepository.delete(existing);
    }

    public ItemDto toDto(Item item) {
        Double avg = reviewRepository.findAverageRatingByItemId(item.getId());
        Long count = reviewRepository.countByItemId(item.getId());
        return new ItemDto(
                item.getId(),
                item.getTitle(),
                item.getDescription(),
                item.getDailyPrice(),
                item.getDepositAmount(),
                item.getLocation(),
                item.getImageUrl(),
                item.getStatus().name(),
                item.getOwner().getId(),
                item.getOwner().getFullName(),
                item.getCategory().getId(),
                item.getCategory().getName(),
                Math.round(avg * 10.0) / 10.0,
                count
        );
    }
}
