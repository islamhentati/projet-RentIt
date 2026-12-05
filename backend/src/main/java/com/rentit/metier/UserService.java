package com.rentit.metier;

import com.rentit.modele.dto.AuthDtos.*;
import com.rentit.modele.entity.User;
import com.rentit.exception.ConflictException;
import com.rentit.exception.ResourceNotFoundException;
import com.rentit.modele.repository.RentalRepository;
import com.rentit.modele.repository.ReviewRepository;
import com.rentit.modele.repository.UserRepository;
import com.rentit.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final ReviewRepository reviewRepository;
    private final RentalRepository rentalRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public UserService(UserRepository userRepository,
                       ReviewRepository reviewRepository,
                       RentalRepository rentalRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.reviewRepository = reviewRepository;
        this.rentalRepository = rentalRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        if (userRepository.existsByEmailIgnoreCase(req.email())) {
            throw new ConflictException("Un compte existe déjà avec cet email : " + req.email());
        }
        User user = new User();
        user.setFullName(req.fullName());
        user.setEmail(req.email().toLowerCase().trim());
        user.setPassword(passwordEncoder.encode(req.password()));
        user.setPhone(req.phone());
        user.setAddress(req.address());
        user.setRole(User.Role.USER);
        User saved = userRepository.save(user);

        String token = jwtService.generateToken(saved.getEmail(), saved.getRole().name(), saved.getId());
        return new AuthResponse(token, toDto(saved));
    }

    public AuthResponse login(LoginRequest req) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.email().toLowerCase().trim(), req.password())
        );
        User user = findByEmail(req.email());
        String token = jwtService.generateToken(user.getEmail(), user.getRole().name(), user.getId());
        return new AuthResponse(token, toDto(user));
    }

    public User findByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable : " + email));
    }

    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable (ID=" + id + ")"));
    }

    public UserDto getProfile(String email) {
        return toDto(findByEmail(email));
    }

    @Transactional
    public UserDto updateProfile(String email, UpdateProfileRequest req) {
        User user = findByEmail(email);
        user.setFullName(req.fullName());
        user.setPhone(req.phone());
        user.setAddress(req.address());
        return toDto(userRepository.save(user));
    }

    /** Liste de tous les utilisateurs (réservé à l'ADMIN au niveau du contrôleur). */
    public List<UserDto> findAll() {
        return userRepository.findAll().stream().map(this::toDto).toList();
    }

    /**
     * Suppression d'un compte. Cohérence des données : refusée (409) si le compte est lié à des locations
     * (comme locataire ou comme propriétaire d'objets loués), pour conserver l'historique financier.
     */
    @Transactional
    public void deleteUser(Long id) {
        User user = findById(id);
        if (rentalRepository.existsByRenterId(id) || rentalRepository.existsByItemOwnerId(id)) {
            throw new ConflictException("Suppression impossible : ce compte est lié à des locations existantes.");
        }
        userRepository.delete(user);
    }

    public UserDto toDto(User user) {
        Double avg = reviewRepository.findAverageRatingByUserId(user.getId());
        return new UserDto(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getAddress(),
                user.getRole().name(),
                Math.round(avg * 10.0) / 10.0
        );
    }
}
