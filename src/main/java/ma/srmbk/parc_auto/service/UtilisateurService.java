
package ma.srmbk.parc_auto.service;

import ma.srmbk.parc_auto.dto.EntiteInscriptionDto;
import ma.srmbk.parc_auto.dto.CreateUtilisateurDto;
import ma.srmbk.parc_auto.dto.InscriptionUtilisateurDto;
import ma.srmbk.parc_auto.dto.UpdateUtilisateurDto;
import ma.srmbk.parc_auto.dto.UtilisateurResponseDto;

import ma.srmbk.parc_auto.entity.Entite;
import ma.srmbk.parc_auto.entity.Utilisateur;

import ma.srmbk.parc_auto.entity.enums.Role;

import ma.srmbk.parc_auto.repository.EntiteRepository;
import ma.srmbk.parc_auto.repository.UtilisateurRepository;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class UtilisateurService {

    private final UtilisateurRepository utilisateurRepository;
    private final EntiteRepository entiteRepository;
    private final PasswordEncoder passwordEncoder;

    public UtilisateurService(
            UtilisateurRepository utilisateurRepository,
            EntiteRepository entiteRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.utilisateurRepository = utilisateurRepository;
        this.entiteRepository = entiteRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // ==================================================
    // INSCRIPTION PUBLIQUE
    // ==================================================

    @Transactional
    public UtilisateurResponseDto inscription(
            InscriptionUtilisateurDto dto
    ) {

        String matricule = dto.getMatricule().trim();
        String email = dto.getEmail().trim().toLowerCase();

        verifierUnicite(matricule, email, null);

        Entite entite = trouverEntiteActive(dto.getEntiteId());

        Utilisateur utilisateur = new Utilisateur();

        utilisateur.setMatricule(matricule);
        utilisateur.setNom(dto.getNom().trim());
        utilisateur.setPrenom(dto.getPrenom().trim());
        utilisateur.setEmail(email);

        utilisateur.setPasswordHash(
                passwordEncoder.encode(dto.getPassword())
        );

        // Inscription publique : AGENT uniquement
        utilisateur.setRole(Role.AGENT);
        utilisateur.setActif(false);
        utilisateur.setMustChangePassword(false);

        utilisateur.setAbsent(false);
        utilisateur.setFailedLoginCount(0);
        utilisateur.setLockedUntil(null);

        utilisateur.setEntite(entite);

        return toResponseDto(utilisateurRepository.save(utilisateur));
    }

    // ==================================================
    // ENTITÉS PROPOSÉES À L'INSCRIPTION
    // ==================================================

    @Transactional(readOnly = true)
    public List<EntiteInscriptionDto> listerEntitesInscription() {

        return entiteRepository
                .findByActifTrueOrderByNomAsc()
                .stream()
                .map(entite -> new EntiteInscriptionDto(
                        entite.getId(),
                        entite.getNom(),
                        entite.getType().name()
                ))
                .toList();
    }

    // ==================================================
    // LISTE DES UTILISATEURS
    // ==================================================

    @Transactional(readOnly = true)
    public List<UtilisateurResponseDto> findAll() {

        return utilisateurRepository
                .findAllByOrderByNomAscPrenomAsc()
                .stream()
                .map(this::toResponseDto)
                .toList();
    }

    // ==================================================
    // CONSULTER UN UTILISATEUR
    // ==================================================

    @Transactional(readOnly = true)
    public UtilisateurResponseDto findOne(String id) {

        Utilisateur utilisateur = utilisateurRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Utilisateur introuvable."
                ));

        return toResponseDto(utilisateur);
    }

    // ==================================================
    // CRÉATION ADMINISTRATIVE
    // ==================================================

    @Transactional
    public UtilisateurResponseDto create(CreateUtilisateurDto dto) {

        String matricule = dto.getMatricule().trim();
        String email = dto.getEmail().trim().toLowerCase();

        verifierUnicite(matricule, email, null);

        if (dto.getRole() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Le rôle est obligatoire."
            );
        }

        Entite entite = trouverEntiteActive(dto.getEntiteId());

        Utilisateur utilisateur = new Utilisateur();

        utilisateur.setMatricule(matricule);
        utilisateur.setNom(dto.getNom().trim());
        utilisateur.setPrenom(dto.getPrenom().trim());
        utilisateur.setEmail(email);

        // Mot de passe temporaire encodé
        utilisateur.setPasswordHash(
                passwordEncoder.encode(dto.getPasswordTemporaire())
        );

        utilisateur.setRole(dto.getRole());

        // Valeurs imposées par le backend
        utilisateur.setMustChangePassword(true);
        utilisateur.setAbsent(false);
        utilisateur.setFailedLoginCount(0);
        utilisateur.setLockedUntil(null);

        // Inactif par défaut
        utilisateur.setActif(
                Boolean.TRUE.equals(dto.getActif())
        );

        utilisateur.setEntite(entite);

        return toResponseDto(utilisateurRepository.save(utilisateur));
    }

    // ==================================================
    // MODIFICATION D'UN UTILISATEUR
    // ==================================================

    @Transactional
    public UtilisateurResponseDto update(
            String id,
            UpdateUtilisateurDto dto
    ) {

        Utilisateur utilisateur = utilisateurRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Utilisateur introuvable."
                ));

        if (dto.getMatricule() != null) {

            String matricule = dto.getMatricule().trim();

            if (matricule.isEmpty()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Le matricule ne peut pas être vide."
                );
            }

            if (utilisateurRepository.existsByMatriculeAndIdNot(
                    matricule, id
            )) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Ce matricule est déjà utilisé."
                );
            }

            utilisateur.setMatricule(matricule);
        }

        if (dto.getNom() != null) {
            utilisateur.setNom(dto.getNom().trim());
        }

        if (dto.getPrenom() != null) {
            utilisateur.setPrenom(dto.getPrenom().trim());
        }

        if (dto.getEmail() != null) {

            String email = dto.getEmail().trim().toLowerCase();

            if (utilisateurRepository.existsByEmailAndIdNot(
                    email, id
            )) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Cette adresse email est déjà utilisée."
                );
            }

            utilisateur.setEmail(email);
        }

        if (dto.getRole() != null) {
            utilisateur.setRole(dto.getRole());
        }

        if (dto.getActif() != null) {
            utilisateur.setActif(dto.getActif());
        }

        if (dto.getAbsent() != null) {
            utilisateur.setAbsent(dto.getAbsent());
        }

        // Distinguer un champ absent d'un champ explicitement null
        if (dto.isEntiteIdPresent()) {

            if (dto.getEntiteId() == null
                    || dto.getEntiteId().isBlank()) {

                utilisateur.setEntite(null);

            } else {
                Entite entite = trouverEntiteActive(dto.getEntiteId());
                utilisateur.setEntite(entite);
            }
        }

        return toResponseDto(utilisateurRepository.save(utilisateur));
    }

    // ==================================================
    // ACTIVATION / DÉSACTIVATION
    // ==================================================

    @Transactional
    public UtilisateurResponseDto changerActivation(
            String id,
            boolean actif
    ) {

        Utilisateur utilisateur = utilisateurRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Utilisateur introuvable."
                ));

        utilisateur.setActif(actif);

        return toResponseDto(utilisateurRepository.save(utilisateur));
    }

    // ==================================================
    // RÉINITIALISATION DU MOT DE PASSE (ADMIN)
    // ==================================================

    /**
     * Attribue un mot de passe temporaire : l'utilisateur devra le changer
     * à sa prochaine connexion. Le compte est aussi déverrouillé.
     */
    @Transactional
    public UtilisateurResponseDto reinitialiserMotDePasse(
            String id,
            String passwordTemporaire,
            String matriculeAdmin
    ) {

        Utilisateur utilisateur = utilisateurRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Utilisateur introuvable."
                ));

        if (utilisateur.getMatricule().equals(matriculeAdmin)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Pour votre propre compte, utilisez « Changer le mot de passe »."
            );
        }

        utilisateur.setPasswordHash(passwordEncoder.encode(passwordTemporaire));
        utilisateur.setMustChangePassword(true);
        utilisateur.setFailedLoginCount(0);
        utilisateur.setLockedUntil(null);

        return toResponseDto(utilisateurRepository.save(utilisateur));
    }

    // ==================================================
    // SUPPRESSION
    // ==================================================

    @Transactional
    public void delete(String id) {

        Utilisateur utilisateur = utilisateurRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Utilisateur introuvable."
                ));

        try {
            utilisateurRepository.delete(utilisateur);
            utilisateurRepository.flush();

        } catch (DataIntegrityViolationException exception) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Impossible de supprimer cet utilisateur : "
                            + "il est lié à d'autres données de l'application."
            );
        }
    }

    // ==================================================
    // MÉTHODES PRIVÉES
    // ==================================================

    private void verifierUnicite(
            String matricule,
            String email,
            String id
    ) {

        boolean matriculeExiste = id == null
                ? utilisateurRepository.existsByMatricule(matricule)
                : utilisateurRepository.existsByMatriculeAndIdNot(
                matricule, id
        );

        if (matriculeExiste) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ce matricule est déjà utilisé."
            );
        }

        boolean emailExiste = id == null
                ? utilisateurRepository.existsByEmail(email)
                : utilisateurRepository.existsByEmailAndIdNot(
                email, id
        );

        if (emailExiste) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cette adresse email est déjà utilisée."
            );
        }
    }

    private Entite trouverEntiteActive(String entiteId) {

        Entite entite = entiteRepository.findById(entiteId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Entité introuvable."
                ));

        if (!Boolean.TRUE.equals(entite.getActif())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "L'entité sélectionnée est inactive."
            );
        }

        return entite;
    }

    // ==================================================
    // CONVERSION ENTITE -> DTO
    // ==================================================

    private UtilisateurResponseDto toResponseDto(
            Utilisateur utilisateur
    ) {

        UtilisateurResponseDto.EntiteResumeDto entiteDto = null;

        if (utilisateur.getEntite() != null) {

            Entite entite = utilisateur.getEntite();

            entiteDto = new UtilisateurResponseDto.EntiteResumeDto(
                    entite.getId(),
                    entite.getNom(),
                    entite.getType().name()
            );
        }

        return new UtilisateurResponseDto(
                utilisateur.getId(),
                utilisateur.getMatricule(),
                utilisateur.getNom(),
                utilisateur.getPrenom(),
                utilisateur.getEmail(),
                utilisateur.getRole(),
                utilisateur.getActif(),
                utilisateur.getMustChangePassword(),
                utilisateur.getAbsent(),
                utilisateur.getEntiteId(),
                entiteDto,
                utilisateur.getCreatedAt(),
                utilisateur.getUpdatedAt()
        );
    }
}
