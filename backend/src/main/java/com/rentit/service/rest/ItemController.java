package com.rentit.service.rest;

import com.rentit.modele.dto.ItemDtos.*;
import com.rentit.metier.ItemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/items")
@Tag(name = "Item Service", description = "Catalogue, recherche et gestion des objets")
public class ItemController {

    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    @GetMapping
    @Operation(summary = "Rechercher et filtrer les objets")
    public List<ItemDto> search(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false, defaultValue = "false") Boolean onlyAvailable) {
        return itemService.search(query, location, categoryId, minPrice, maxPrice, onlyAvailable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter les détails d'un objet")
    public ItemDto getById(@PathVariable Long id) {
        return itemService.findById(id);
    }

    @GetMapping("/mine")
    @Operation(summary = "Lister mes objets publiés")
    public List<ItemDto> getMyItems(Authentication auth) {
        return itemService.findByOwnerEmail(auth.getName());
    }

    @PostMapping
    @Operation(summary = "Publier un nouvel objet")
    public ResponseEntity<ItemDto> create(@Valid @RequestBody ItemRequest req, Authentication auth) {
        ItemDto created = itemService.create(req, auth.getName());
        return ResponseEntity.created(URI.create("/api/items/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un objet")
    public ItemDto update(@PathVariable Long id, @Valid @RequestBody ItemRequest req, Authentication auth) {
        return itemService.update(id, req, auth.getName());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un objet")
    public ResponseEntity<Void> delete(@PathVariable Long id, Authentication auth) {
        itemService.delete(id, auth.getName());
        return ResponseEntity.noContent().build();
    }
}
