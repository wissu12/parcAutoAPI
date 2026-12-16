
package ma.srmbk.parc_auto.service;

import ma.srmbk.parc_auto.dto.GestionnaireResponseDto;
import ma.srmbk.parc_auto.dto.LocaliteResponseDto;
import ma.srmbk.parc_auto.dto.CreateLocaliteDto;
import ma.srmbk.parc_auto.dto.UpdateLocaliteDto;

import ma.srmbk.parc_auto.entity.Localite;
import ma.srmbk.parc_auto.entity.Utilisateur;

import ma.srmbk.parc_auto.entity.enums.Role;

import ma.srmbk.parc_auto.repository.LocaliteRepository;
import ma.srmbk.parc_auto.repository.UtilisateurRepository;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class LocaliteService {

    private final LocaliteRepository localiteRepository;
    private final UtilisateurRepository utilisateurRepository;

    public LocaliteService(
            LocaliteRepository localiteRepository,
            UtilisateurRepository utilisateurRepository
    ) {
        this.localiteRepository = localiteRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    // ============================================================
    // LISTE DES LOCALITES
    // ============================================================

    @Transactional(readOnly = true)
    public List<LocaliteResponseDto> findAll() {

        return localiteRepository.findAllByOrderByNomAsc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // ============================================================
    // LISTE DES GESTIONNAIRES ACTIFS
    // ============================================================

    @Transactional(readOnly = true)
    public List<GestionnaireResponseDto> findGestionnaires() {

        return utilisateurRepository
                .findByRoleAndActifTrueOrderByNomAscPrenomAsc(Role.GESTIONNAIRE)
                .stream()
                .map(this::toGestionnaireResponse)
                .toList();
    }

    // ============================================================
    // VERIFICATION DU GESTIONNAIRE
    // ============================================================

    private Utilisateur verifierGestionnaire(String gestionnaireId) {

        return utilisateurRepository
                .findByIdAndRoleAndActifTrue(
                        gestionnaireId,
                        Role.GESTIONNAIRE
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Gestionnaire introuvable, inactif ou ne possédant pas le rôle GESTIONNAIRE."
                ));
    }

    // ============================================================
    // CREATION
    // ============================================================

    public LocaliteResponseDto create(CreateLocaliteDto dto) {

        String code = dto.getCode().trim().toUpperCase();
        String nom = dto.getNom().trim();

        verifierUnicite(code, nom, null);

        Localite localite = new Localite();

        localite.setCode(code);
        localite.setNom(nom);
        localite.setActif(dto.getActif() != null ? dto.getActif() : true);

        if (dto.getGestionnaireId() != null
                && !dto.getGestionnaireId().isBlank()) {

            Utilisateur gestionnaire =
                    verifierGestionnaire(dto.getGestionnaireId());

            localite.setGestionnaireId(gestionnaire.getId());
        }

        return toResponse(saveLocalite(localite));
    }

    // ============================================================
    // MODIFICATION
    // ============================================================

    public LocaliteResponseDto update(String id, UpdateLocaliteDto dto) {

        Localite localite = localiteRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Localité introuvable."
                ));

        if (dto.getCode() != null) {
            localite.setCode(dto.getCode().trim().toUpperCase());
        }

        if (dto.getNom() != null) {
            localite.setNom(dto.getNom().trim());
        }

        if (dto.getActif() != null) {
            localite.setActif(dto.getActif());
        }

        // gestionnaireId :
        // propriété absente = conserver l'affectation actuelle
        // null ou vide = désaffecter
        // UUID = affecter un gestionnaire

        if (dto.isGestionnaireIdPresent()) {

            String gestionnaireId = dto.getGestionnaireId();

            if (gestionnaireId == null || gestionnaireId.isBlank()) {

                localite.setGestionnaireId(null);

            } else {

                Utilisateur gestionnaire =
                        verifierGestionnaire(gestionnaireId);

                localite.setGestionnaireId(gestionnaire.getId());
            }
        }

        verifierUnicite(
                localite.getCode(),
                localite.getNom(),
                localite.getId()
        );

        Localite saved = saveLocalite(localite);

        return toResponse(saved);
    }

    // ============================================================
    // SUPPRESSION
    // ============================================================

    public void remove(String id) {

        Localite localite = localiteRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Localité introuvable."
                ));

        try {

            localiteRepository.delete(localite);
            localiteRepository.flush();

        } catch (DataIntegrityViolationException e) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cette localité est associée à des entités ou des véhicules. Désactivez-la au lieu de la supprimer."
            );
        }
    }

    // ============================================================
    // VERIFICATION DES DOUBLONS
    // ============================================================

    private void verifierUnicite(
            String code,
            String nom,
            String idExclu
    ) {

        localiteRepository.findByCode(code)
                .filter(localite -> !localite.getId().equals(idExclu))
                .ifPresent(localite -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Le code de cette localité est déjà utilisé."
                    );
                });

        localiteRepository.findByNom(nom)
                .filter(localite -> !localite.getId().equals(idExclu))
                .ifPresent(localite -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Le nom de cette localité est déjà utilisé."
                    );
                });
    }

    // ============================================================
    // SAUVEGARDE
    // ============================================================

    private Localite saveLocalite(Localite localite) {

        try {

            return localiteRepository.saveAndFlush(localite);

        } catch (DataIntegrityViolationException e) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Le code ou le nom de cette localité est déjà utilisé."
            );
        }
    }

    // ============================================================
    // CONVERSION DTO
    // ============================================================

    private LocaliteResponseDto toResponse(Localite localite) {

        GestionnaireResponseDto gestionnaireDto = null;

        if (localite.getGestionnaireId() != null) {

            gestionnaireDto = utilisateurRepository
                    .findById(localite.getGestionnaireId())
                    .map(this::toGestionnaireResponse)
                    .orElse(null);
        }

        return new LocaliteResponseDto(
                localite.getId(),
                localite.getCode(),
                localite.getNom(),
                localite.getActif(),
                localite.getGestionnaireId(),
                gestionnaireDto,
                localite.getCreatedAt(),
                localite.getUpdatedAt()
        );
    }

    private GestionnaireResponseDto toGestionnaireResponse(
            Utilisateur utilisateur
    ) {

        return new GestionnaireResponseDto(
                utilisateur.getId(),
                utilisateur.getMatricule(),
                utilisateur.getNom(),
                utilisateur.getPrenom(),
                utilisateur.getEmail()
        );
    }
}
