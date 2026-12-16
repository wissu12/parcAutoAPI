
package ma.srmbk.parc_auto.service;

import ma.srmbk.parc_auto.dto.CreateEntiteDto;
import ma.srmbk.parc_auto.dto.EntiteResponseDto;
import ma.srmbk.parc_auto.dto.UpdateEntiteDto;
import ma.srmbk.parc_auto.entity.Entite;
import ma.srmbk.parc_auto.entity.Localite;
import ma.srmbk.parc_auto.entity.Utilisateur;
import ma.srmbk.parc_auto.entity.enums.TypeEntite;
import ma.srmbk.parc_auto.repository.EntiteRepository;
import ma.srmbk.parc_auto.repository.LocaliteRepository;
import ma.srmbk.parc_auto.repository.UtilisateurRepository;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class EntiteService {

    private final EntiteRepository entiteRepository;
    private final LocaliteRepository localiteRepository;
    private final UtilisateurRepository utilisateurRepository;

    public EntiteService(
            EntiteRepository entiteRepository,
            LocaliteRepository localiteRepository,
            UtilisateurRepository utilisateurRepository
    ) {
        this.entiteRepository = entiteRepository;
        this.localiteRepository = localiteRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    // Hiérarchie autorisée des entités
    private static final Map<TypeEntite, Set<TypeEntite>> PARENTS_AUTORISES = Map.of(
            TypeEntite.DG, Set.of(),
            TypeEntite.DGA, Set.of(TypeEntite.DG),
            TypeEntite.DIRECTION, Set.of(TypeEntite.DG, TypeEntite.DGA),
            TypeEntite.DEPARTEMENT, Set.of(
                    TypeEntite.DG,
                    TypeEntite.DGA,
                    TypeEntite.DIRECTION
            ),
            TypeEntite.DIVISION, Set.of(
                    TypeEntite.DG,
                    TypeEntite.DGA,
                    TypeEntite.DIRECTION,
                    TypeEntite.DEPARTEMENT
            ),
            TypeEntite.SERVICE, Set.of(
                    TypeEntite.DG,
                    TypeEntite.DGA,
                    TypeEntite.DIRECTION,
                    TypeEntite.DEPARTEMENT,
                    TypeEntite.DIVISION
            )
    );

    // --------------------------------------------------
    // CONSULTATION
    // --------------------------------------------------

    @Transactional(readOnly = true)
    public List<EntiteResponseDto> findAll() {

        return entiteRepository.findAllByOrderByNomAsc()
                .stream()
                .map(this::toResponseDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public EntiteResponseDto findOne(String id) {

        Entite entite = getEntiteOrThrow(id);

        return toResponseDto(entite);
    }

    // --------------------------------------------------
    // CREATION
    // --------------------------------------------------

    @Transactional
    public EntiteResponseDto create(CreateEntiteDto dto) {

        checkLocalite(dto.getLocaliteId());

        checkResponsable(dto.getResponsableId());

        if (dto.getType() == TypeEntite.DG) {
            checkUniqueDG(null);
        }

        checkParent(dto.getType(), dto.getParentId(), null);

        Entite entite = new Entite();

        entite.setNom(dto.getNom().trim());
        entite.setType(dto.getType());
        entite.setLocaliteId(dto.getLocaliteId());
        entite.setParentId(dto.getParentId());
        entite.setResponsableId(dto.getResponsableId());
        entite.setActif(dto.getActif() != null ? dto.getActif() : true);

        Entite saved = entiteRepository.save(entite);

        return toResponseDto(saved);
    }

    // --------------------------------------------------
    // MODIFICATION
    // --------------------------------------------------

    @Transactional
    public EntiteResponseDto update(String id, UpdateEntiteDto dto) {

        Entite entite = getEntiteOrThrow(id);

        TypeEntite newType =
                dto.getType() != null ? dto.getType() : entite.getType();

        String newLocaliteId =
                dto.getLocaliteId() != null
                        ? dto.getLocaliteId()
                        : entite.getLocaliteId();

        String newParentId =
                dto.isParentIdPresent()
                        ? dto.getParentId()
                        : entite.getParentId();

        String newResponsableId =
                dto.isResponsableIdPresent()
                        ? dto.getResponsableId()
                        : entite.getResponsableId();

        checkLocalite(newLocaliteId);

        checkResponsable(newResponsableId);

        if (newType == TypeEntite.DG) {
            checkUniqueDG(id);
        }

        checkParent(newType, newParentId, id);

        if (newType != entite.getType()) {
            checkChildrenTypes(id, newType);
        }

        if (dto.getNom() != null) {
            entite.setNom(dto.getNom().trim());
        }

        if (dto.getActif() != null) {
            entite.setActif(dto.getActif());
        }

        entite.setType(newType);
        entite.setLocaliteId(newLocaliteId);
        entite.setParentId(newParentId);
        entite.setResponsableId(newResponsableId);

        Entite saved = entiteRepository.save(entite);

        return toResponseDto(saved);
    }

    // --------------------------------------------------
    // SUPPRESSION
    // --------------------------------------------------

    @Transactional
    public void remove(String id) {

        Entite entite = getEntiteOrThrow(id);

        if (entite.getType() == TypeEntite.DG) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La Direction Générale ne peut pas être supprimée."
            );
        }

        if (entiteRepository.countByParentId(id) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Impossible de supprimer cette entité : elle possède des entités enfants."
            );
        }

        if (entite.getUtilisateurs() != null
                && !entite.getUtilisateurs().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Impossible de supprimer cette entité : des utilisateurs y sont rattachés."
            );
        }

        try {
            entiteRepository.delete(entite);
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Impossible de supprimer cette entité car elle est encore utilisée."
            );
        }
    }

    // --------------------------------------------------
    // VERIFICATIONS
    // --------------------------------------------------

    private Entite getEntiteOrThrow(String id) {

        return entiteRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Entité introuvable."
                ));
    }

    private void checkLocalite(String localiteId) {

        Localite localite = localiteRepository.findById(localiteId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Localité introuvable."
                ));

        if (!Boolean.TRUE.equals(localite.getActif())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La localité sélectionnée est inactive."
            );
        }
    }

    private void checkResponsable(String responsableId) {

        if (responsableId == null) {
            return;
        }

        if (!utilisateurRepository.existsById(responsableId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Responsable introuvable."
            );
        }
    }

    private void checkUniqueDG(String currentId) {

        entiteRepository.findByType(TypeEntite.DG)
                .ifPresent(existing -> {
                    if (currentId == null
                            || !existing.getId().equals(currentId)) {
                        throw new ResponseStatusException(
                                HttpStatus.CONFLICT,
                                "Une Direction Générale existe déjà."
                        );
                    }
                });
    }

    private void checkParent(
            TypeEntite type,
            String parentId,
            String currentId
    ) {

        if (type == TypeEntite.DG) {

            if (parentId != null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "La Direction Générale ne peut pas avoir de parent."
                );
            }

            return;
        }

        if (parentId == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Une entité de type " + type + " doit avoir une entité parente."
            );
        }

        if (parentId.equals(currentId)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Une entité ne peut pas être son propre parent."
            );
        }

        Entite parent = getEntiteOrThrow(parentId);

        Set<TypeEntite> parentsAutorises = PARENTS_AUTORISES.get(type);

        if (parentsAutorises == null
                || !parentsAutorises.contains(parent.getType())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Le type de l'entité parente n'est pas autorisé pour " + type + "."
            );
        }

        // Vérification des cycles dans la hiérarchie
        String ancestorId = parent.getParentId();
        Set<String> visited = new java.util.HashSet<>();

        while (ancestorId != null) {

            if (ancestorId.equals(currentId)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Cette modification créerait un cycle dans la hiérarchie."
                );
            }

            if (!visited.add(ancestorId)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Une anomalie de cycle existe déjà dans la hiérarchie."
                );
            }

            Entite ancestor = entiteRepository.findById(ancestorId)
                    .orElse(null);

            if (ancestor == null) {
                break;
            }

            ancestorId = ancestor.getParentId();
        }
    }

    private void checkChildrenTypes(
            String entiteId,
            TypeEntite newType
    ) {

        List<Entite> enfants = entiteRepository.findByParentId(entiteId);

        for (Entite enfant : enfants) {

            Set<TypeEntite> parentsAutorises =
                    PARENTS_AUTORISES.get(enfant.getType());

            if (parentsAutorises == null
                    || !parentsAutorises.contains(newType)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Impossible de modifier le type : le type de l'entité enfant "
                                + enfant.getNom()
                                + " ne serait plus compatible."
                );
            }
        }
    }

    // --------------------------------------------------
    // CONVERSION ENTITE -> DTO
    // --------------------------------------------------

    private EntiteResponseDto toResponseDto(Entite entite) {

        EntiteResponseDto.LocaliteResumeDto localiteDto = null;

        if (entite.getLocalite() != null) {
            Localite localite = entite.getLocalite();

            localiteDto = new EntiteResponseDto.LocaliteResumeDto(
                    localite.getId(),
                    localite.getCode(),
                    localite.getNom()
            );
        }

        EntiteResponseDto.EntiteResumeDto parentDto = null;

        if (entite.getParent() != null) {
            parentDto = toEntiteResumeDto(entite.getParent());
        }

        List<EntiteResponseDto.EntiteResumeDto> enfantsDto =
                entite.getEnfants() == null
                        ? List.of()
                        : entite.getEnfants()
                        .stream()
                        .map(this::toEntiteResumeDto)
                        .toList();

        EntiteResponseDto.UtilisateurResumeDto responsableDto = null;

        if (entite.getResponsable() != null) {
            responsableDto = toUtilisateurResumeDto(entite.getResponsable());
        }

        List<EntiteResponseDto.UtilisateurResumeDto> utilisateursDto =
                entite.getUtilisateurs() == null
                        ? List.of()
                        : entite.getUtilisateurs()
                        .stream()
                        .map(this::toUtilisateurResumeDto)
                        .toList();

        return new EntiteResponseDto(
                entite.getId(),
                entite.getLocaliteId(),
                localiteDto,
                entite.getType(),
                entite.getParentId(),
                parentDto,
                enfantsDto,
                entite.getNom(),
                entite.getActif(),
                entite.getResponsableId(),
                responsableDto,
                utilisateursDto,
                entite.getCreatedAt(),
                entite.getUpdatedAt()
        );
    }

    private EntiteResponseDto.EntiteResumeDto toEntiteResumeDto(
            Entite entite
    ) {

        return new EntiteResponseDto.EntiteResumeDto(
                entite.getId(),
                entite.getNom(),
                entite.getType(),
                entite.getActif()
        );
    }

    private EntiteResponseDto.UtilisateurResumeDto toUtilisateurResumeDto(
            Utilisateur utilisateur
    ) {

        return new EntiteResponseDto.UtilisateurResumeDto(
                utilisateur.getId(),
                utilisateur.getMatricule(),
                utilisateur.getNom(),
                utilisateur.getPrenom(),
                utilisateur.getEmail(),
                utilisateur.getRole()
        );
    }
}
