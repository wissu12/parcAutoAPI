
package ma.srmbk.parc_auto.service;

import io.jsonwebtoken.JwtException;
import ma.srmbk.parc_auto.dto.AuthResponseDto;
import ma.srmbk.parc_auto.dto.ChangePasswordDto;
import ma.srmbk.parc_auto.dto.LoginDto;
import ma.srmbk.parc_auto.entity.Utilisateur;
import ma.srmbk.parc_auto.repository.UtilisateurRepository;
import ma.srmbk.parc_auto.security.CustomUserDetailsService;
import ma.srmbk.parc_auto.security.JwtService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@Service
public class AuthService {

    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final int LOCK_DURATION_MINUTES = 15;

    private final UtilisateurRepository utilisateurRepository;
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    @Value("${jwt.expiration}")
    private long jwtExpiration;

    public AuthService(
            UtilisateurRepository utilisateurRepository,
            AuthenticationManager authenticationManager,
            CustomUserDetailsService userDetailsService,
            JwtService jwtService,
            PasswordEncoder passwordEncoder
    ) {
        this.utilisateurRepository = utilisateurRepository;
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public AuthResponseDto login(LoginDto dto) {

        String matricule = dto.matricule().trim();

        Utilisateur utilisateur = utilisateurRepository
                .findByMatricule(matricule)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Matricule ou mot de passe incorrect."
                ));

        // Vérifier si le compte est actif
        if (!Boolean.TRUE.equals(utilisateur.getActif())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Votre compte est désactivé. Contactez l'administrateur."
            );
        }

        // Vérifier le verrouillage
        LocalDateTime maintenant = LocalDateTime.now();

        if (utilisateur.getLockedUntil() != null) {

            if (utilisateur.getLockedUntil().isAfter(maintenant)) {
                throw new ResponseStatusException(
                        HttpStatus.LOCKED,
                        "Compte temporairement verrouillé. Réessayez après 15 minutes."
                );
            }

            // Le verrouillage a expiré
            utilisateur.setLockedUntil(null);
            utilisateur.setFailedLoginCount(0);
            utilisateurRepository.save(utilisateur);
        }

        // Authentification avec Spring Security et BCrypt
        try {

            Authentication authentication =
                    authenticationManager.authenticate(
                            new UsernamePasswordAuthenticationToken(
                                    matricule,
                                    dto.password()
                            )
                    );

            UserDetails userDetails =
                    (UserDetails) authentication.getPrincipal();

            // Réinitialiser les tentatives après connexion réussie
            utilisateur.setFailedLoginCount(0);
            utilisateur.setLockedUntil(null);

            utilisateurRepository.save(utilisateur);

            // Générer le JWT
            String token = jwtService.generateToken(userDetails);

            return new AuthResponseDto(
                    token,
                    "Bearer",
                    jwtExpiration,
                    utilisateur.getId(),
                    utilisateur.getMatricule(),
                    utilisateur.getNom(),
                    utilisateur.getPrenom(),
                    utilisateur.getEmail(),
                    utilisateur.getRole().name(),
                    utilisateur.getMustChangePassword()
            );

        } catch (BadCredentialsException exception) {

            int failedAttempts =
                    utilisateur.getFailedLoginCount() == null
                            ? 0
                            : utilisateur.getFailedLoginCount();

            failedAttempts++;

            utilisateur.setFailedLoginCount(failedAttempts);

            if (failedAttempts >= MAX_FAILED_ATTEMPTS) {

                utilisateur.setLockedUntil(
                        maintenant.plusMinutes(LOCK_DURATION_MINUTES)
                );

                utilisateurRepository.save(utilisateur);

                throw new ResponseStatusException(
                        HttpStatus.LOCKED,
                        "Trop de tentatives incorrectes. Compte verrouillé pendant 15 minutes."
                );
            }

            utilisateurRepository.save(utilisateur);

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Matricule ou mot de passe incorrect. Tentatives restantes : "
                            + (MAX_FAILED_ATTEMPTS - failedAttempts)
            );
        }
    }

    /**
     * Changement du mot de passe par l'utilisateur connecté.
     */
    @Transactional
    public void changePassword(String matricule, ChangePasswordDto dto) {

        Utilisateur utilisateur = utilisateurRepository
                .findByMatricule(matricule)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Utilisateur introuvable."
                ));

        if (!passwordEncoder.matches(dto.currentPassword(), utilisateur.getPasswordHash())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Le mot de passe actuel est incorrect."
            );
        }

        if (dto.currentPassword().equals(dto.newPassword())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Le nouveau mot de passe doit être différent de l'actuel."
            );
        }

        utilisateur.setPasswordHash(passwordEncoder.encode(dto.newPassword()));
        utilisateur.setMustChangePassword(false);

        utilisateurRepository.save(utilisateur);
    }
}
