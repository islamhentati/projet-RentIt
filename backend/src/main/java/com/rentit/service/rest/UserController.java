package com.rentit.service.rest;

import com.rentit.modele.dto.AuthDtos.*;
import com.rentit.metier.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@Tag(name = "User Service", description = "Gestion du profil utilisateur")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    @Operation(summary = "Consulter mon profil")
    public UserDto getMyProfile(Authentication auth) {
        return userService.getProfile(auth.getName());
    }

    @PutMapping("/me")
    @Operation(summary = "Modifier mon profil")
    public UserDto updateMyProfile(Authentication auth, @Valid @RequestBody UpdateProfileRequest req) {
        return userService.updateProfile(auth.getName(), req);
    }

    @DeleteMapping("/me")
    @Operation(summary = "Supprimer mon compte (refusé s'il est lié à des locations)")
    public ResponseEntity<Void> deleteMyAccount(Authentication auth) {
        userService.deleteUser(userService.findByEmail(auth.getName()).getId());
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Lister les utilisateurs (ADMIN)")
    public List<UserDto> getAll() {
        return userService.findAll();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Supprimer un utilisateur (ADMIN)")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un profil public par ID")
    public UserDto getUserById(@PathVariable Long id) {
        return userService.toDto(userService.findById(id));
    }
}
