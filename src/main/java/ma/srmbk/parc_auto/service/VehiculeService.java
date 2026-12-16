
package ma.srmbk.parc_auto.service;

import jakarta.persistence.criteria.Predicate;
import ma.srmbk.parc_auto.dto.CreateVehiculeDto;
import ma.srmbk.parc_auto.dto.ListVehiculesDto;
import ma.srmbk.parc_auto.dto.PageVehiculeResponseDto;
import ma.srmbk.parc_auto.dto.UpdateVehiculeDto;
import ma.srmbk.parc_auto.dto.VehiculeResponseDto;
import ma.srmbk.parc_auto.entity.Localite;
import ma.srmbk.parc_auto.entity.Utilisateur;
import ma.srmbk.parc_auto.entity.Vehicule;
import ma.srmbk.parc_auto.entity.enums.Role;
import ma.srmbk.parc_auto.repository.AttributionRepository;
import ma.srmbk.parc_auto.repository.LocaliteRepository;
import ma.srmbk.parc_auto.repository.UtilisateurRepository;
import ma.srmbk.parc_auto.repository.VehiculeRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class VehiculeService {

    private final VehiculeRepository vehiculeRepository;
    private final LocaliteRepository localiteRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final AttributionRepository attributionRepository;

    public VehiculeService(
            VehiculeRepository vehiculeRepository,
            LocaliteRepository localiteRepository,
            UtilisateurRepository utilisateurRepository,
            AttributionRepository attributionRepository
    ) {
        this.vehiculeRepository = vehiculeRepository;
        this.localiteRepository = localiteRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.attributionRepository = attributionRepository;
    }

    // =========================================================
    // UTILISATEUR CONNECTÉ
    // =========================================================

    private Utilisateur getUtilisateurConnecte() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()
                || authentication.getName() == null
                || authentication.getName().equals("anonymousUser")) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentification obligatoire."
            );
        }

        Utilisateur utilisateur = utilisateurRepository
                .findByMatricule(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Utilisateur connecté introuvable."
                ));

        if (!Boolean.TRUE.equals(utilisateur.getActif())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Votre compte est désactivé."
            );
        }

        return utilisateur;
    }

    private void verifierAccesModule(Utilisateur utilisateur) {

        if (utilisateur.getRole() != Role.ADMIN
                && utilisateur.getRole() != Role.GESTIONNAIRE) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Vous n'avez pas accès au module des véhicules."
            );
        }
    }

    // =========================================================
    // LOCALITÉS ACCESSIBLES
    // =========================================================

    private List<Localite> getLocalitesGestionnaire(Utilisateur utilisateur) {

        List<Localite> localites =
                localiteRepository.findByGestionnaireIdOrderByNomAsc(
                        utilisateur.getId()
                );

        if (localites.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Aucune localité n'est rattachée à votre compte."
            );
        }

        return localites;
    }

    private Set<String> getLocaliteIdsGestionnaire(Utilisateur utilisateur) {

        return getLocalitesGestionnaire(utilisateur)
                .stream()
                .map(Localite::getId)
                .collect(Collectors.toSet());
    }

    /**
     * Vérifie qu'un gestionnaire possède bien la localité demandée.
     */
    private Localite verifierLocaliteGestionnaire(
            Utilisateur utilisateur,
            String localiteId
    ) {

        if (localiteId == null || localiteId.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La localité du véhicule est obligatoire."
            );
        }

        return getLocalitesGestionnaire(utilisateur)
                .stream()
                .filter(localite -> localite.getId().equals(localiteId))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Vous ne pouvez pas gérer les véhicules de cette localité."
                ));
    }

    private Localite getLocaliteExistante(String localiteId) {

        if (localiteId == null || localiteId.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La localité est obligatoire."
            );
        }

        return localiteRepository.findById(localiteId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "La localité indiquée n'existe pas."
                ));
    }

    // =========================================================
    // LISTE DES LOCALITÉS ACCESSIBLES
    // =========================================================

    @Transactional(readOnly = true)
    public List<VehiculeResponseDto.LocaliteResumeDto> listLocalites() {

        Utilisateur utilisateur = getUtilisateurConnecte();
        verifierAccesModule(utilisateur);

        List<Localite> localites;

        if (utilisateur.getRole() == Role.ADMIN) {
            localites = localiteRepository.findAllByOrderByNomAsc();
        } else {
            localites = getLocalitesGestionnaire(utilisateur);
        }

        return localites.stream()
                .map(localite ->
                        new VehiculeResponseDto.LocaliteResumeDto(
                                localite.getId(),
                                localite.getCode(),
                                localite.getNom()
                        )
                )
                .toList();
    }

    // =========================================================
    // LISTE DES VÉHICULES AVEC FILTRES ET PAGINATION
    // =========================================================

    @Transactional(readOnly = true)
    public PageVehiculeResponseDto list(ListVehiculesDto filtre) {

        Utilisateur utilisateur = getUtilisateurConnecte();
        verifierAccesModule(utilisateur);

        int page = filtre.getPage() != null ? filtre.getPage() : 1;
        int limit = filtre.getLimit() != null ? filtre.getLimit() : 20;

        if (page < 1 || limit < 1 || limit > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Paramètres de pagination invalides."
            );
        }

        String sortBy = filtre.getSortBy() != null
                ? filtre.getSortBy()
                : "matricule";

        Set<String> colonnesAutorisees = Set.of(
                "matricule",
                "marque",
                "genre",
                "modeAcquisition",
                "carburant",
                "gps",
                "statut",
                "utilisation",
                "kilometrage"
        );

        if (!colonnesAutorisees.contains(sortBy)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Colonne de tri non autorisée."
            );
        }

        Sort.Direction direction = "DESC".equalsIgnoreCase(filtre.getSortDir())
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;

        Pageable pageable = PageRequest.of(
                page - 1,
                limit,
                Sort.by(direction, sortBy).and(Sort.by(Sort.Direction.ASC, "matricule"))
        );

        Specification<Vehicule> specification =
                (root, query, cb) -> cb.conjunction();

        // ADMIN : toutes les localités, ou celle demandée.
        if (utilisateur.getRole() == Role.ADMIN) {

            if (filtre.getLocaliteId() != null
                    && !filtre.getLocaliteId().isBlank()) {

                getLocaliteExistante(filtre.getLocaliteId());

                specification = specification.and(
                        (root, query, cb) ->
                                cb.equal(root.get("localiteId"), filtre.getLocaliteId())
                );
            }

        } else {

            // GESTIONNAIRE : uniquement ses localités.
            Set<String> localiteIds = getLocaliteIdsGestionnaire(utilisateur);

            if (filtre.getLocaliteId() != null
                    && !filtre.getLocaliteId().isBlank()) {

                if (!localiteIds.contains(filtre.getLocaliteId())) {
                    throw new ResponseStatusException(
                            HttpStatus.FORBIDDEN,
                            "Vous ne pouvez pas consulter cette localité."
                    );
                }

                specification = specification.and(
                        (root, query, cb) ->
                                cb.equal(root.get("localiteId"), filtre.getLocaliteId())
                );

            } else {

                specification = specification.and(
                        (root, query, cb) ->
                                root.get("localiteId").in(localiteIds)
                );
            }
        }

        if (filtre.getStatut() != null) {
            specification = specification.and(
                    (root, query, cb) ->
                            cb.equal(root.get("statut"), filtre.getStatut())
            );
        }

        if (filtre.getCategorie() != null) {
            specification = specification.and(
                    (root, query, cb) ->
                            cb.equal(root.get("categorie"), filtre.getCategorie())
            );
        }

        if (filtre.getModeAcquisition() != null) {
            specification = specification.and(
                    (root, query, cb) ->
                            cb.equal(root.get("modeAcquisition"),
                                    filtre.getModeAcquisition())
            );
        }

        if (filtre.getGenre() != null && !filtre.getGenre().isBlank()) {
            String genre = filtre.getGenre().trim().toLowerCase(Locale.ROOT);

            specification = specification.and(
                    (root, query, cb) ->
                            cb.like(
                                    cb.lower(root.get("genre")),
                                    "%" + genre + "%"
                            )
            );
        }

        if (filtre.getSearch() != null && !filtre.getSearch().isBlank()) {

            String recherche = "%"
                    + filtre.getSearch().trim().toLowerCase(Locale.ROOT)
                    + "%";

            specification = specification.and(
                    (root, query, cb) -> {

                        Predicate matricule = cb.like(
                                cb.lower(root.get("matricule")),
                                recherche
                        );

                        Predicate marque = cb.like(
                                cb.lower(root.get("marque")),
                                recherche
                        );

                        Predicate genre = cb.like(
                                cb.lower(root.get("genre")),
                                recherche
                        );

                        Predicate utilisation = cb.like(
                                cb.lower(root.get("utilisation")),
                                recherche
                        );

                        return cb.or(
                                matricule,
                                marque,
                                genre,
                                utilisation
                        );
                    }
            );
        }

        Page<Vehicule> resultat =
                vehiculeRepository.findAll(specification, pageable);

        List<VehiculeResponseDto> donnees = resultat.getContent()
                .stream()
                .map(this::toResponse)
                .toList();

        return new PageVehiculeResponseDto(
                donnees,
                resultat.getTotalElements(),
                page,
                limit,
                Math.max(1, resultat.getTotalPages())
        );
    }

    // =========================================================
    // CONSULTER UN VÉHICULE
    // =========================================================

    @Transactional(readOnly = true)
    public VehiculeResponseDto findOne(String id) {

        Utilisateur utilisateur = getUtilisateurConnecte();
        verifierAccesModule(utilisateur);

        Vehicule vehicule = vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Véhicule introuvable."
                ));

        verifierAccesVehicule(utilisateur, vehicule);

        return toResponse(vehicule);
    }

    private void verifierAccesVehicule(
            Utilisateur utilisateur,
            Vehicule vehicule
    ) {

        if (utilisateur.getRole() == Role.ADMIN) {
            return;
        }

        Set<String> localiteIds = getLocaliteIdsGestionnaire(utilisateur);

        if (!localiteIds.contains(vehicule.getLocaliteId())) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Véhicule introuvable."
            );
        }
    }

    // =========================================================
    // CRÉER UN VÉHICULE
    // =========================================================

    public VehiculeResponseDto create(CreateVehiculeDto dto) {

        Utilisateur utilisateur = getUtilisateurConnecte();
        verifierAccesModule(utilisateur);

        String matricule = normaliserMatricule(dto.getMatricule());

        if (vehiculeRepository.existsByMatricule(matricule)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Un véhicule avec ce matricule existe déjà."
            );
        }

        Localite localite;

        if (utilisateur.getRole() == Role.ADMIN) {

            localite = getLocaliteExistante(dto.getLocaliteId());

        } else {

            // Le gestionnaire choisit une localité parmi celles qui lui sont affectées.
            localite = verifierLocaliteGestionnaire(
                    utilisateur,
                    dto.getLocaliteId()
            );
        }

        verifierDates(dto.getDateMiseEnService(), dto.getDateFinLocation());

        Vehicule vehicule = new Vehicule();

        vehicule.setLocaliteId(localite.getId());
        vehicule.setMatricule(matricule);
        vehicule.setMarque(normaliserObligatoire(dto.getMarque(), "La marque"));
        vehicule.setGenre(normaliserObligatoire(dto.getGenre(), "Le genre"));
        vehicule.setModeAcquisition(dto.getModeAcquisition());

        if (dto.getCategorie() != null) {
            vehicule.setCategorie(dto.getCategorie());
        }

        if (dto.getCarburant() != null) {
            vehicule.setCarburant(normaliserOptionnel(dto.getCarburant()));
        }

        if (dto.getStatut() != null) {
            vehicule.setStatut(dto.getStatut());
        }

        vehicule.setKilometrage(dto.getKilometrage());
        vehicule.setNombrePlaces(dto.getNombrePlaces());
        vehicule.setDateMiseEnService(dto.getDateMiseEnService());
        vehicule.setExMarcheLocation(normaliserOptionnel(dto.getExMarcheLocation()));
        vehicule.setMarcheLocation(normaliserOptionnel(dto.getMarcheLocation()));
        vehicule.setDateFinLocation(dto.getDateFinLocation());
        vehicule.setCarteCarburant(normaliserOptionnel(dto.getCarteCarburant()));
        vehicule.setUtilisation(normaliserOptionnel(dto.getUtilisation()));
        vehicule.setOrigine(normaliserOptionnel(dto.getOrigine()));

        if (dto.getGps() != null) {
            vehicule.setGps(dto.getGps());
        }

        Vehicule sauvegarde = vehiculeRepository.save(vehicule);

        return findOne(sauvegarde.getId());
    }

    // =========================================================
    // MODIFIER UN VÉHICULE
    // =========================================================

    public VehiculeResponseDto update(String id, UpdateVehiculeDto dto) {

        Utilisateur utilisateur = getUtilisateurConnecte();
        verifierAccesModule(utilisateur);

        Vehicule vehicule = vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Véhicule introuvable."
                ));

        verifierAccesVehicule(utilisateur, vehicule);

        // Seul ADMIN peut modifier la localité.
        if (dto.isLocaliteIdPresent()) {

            if (utilisateur.getRole() != Role.ADMIN) {
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Seul un administrateur peut transférer un véhicule vers une autre localité."
                );
            }

            Localite nouvelleLocalite =
                    getLocaliteExistante(dto.getLocaliteId());

            vehicule.setLocaliteId(nouvelleLocalite.getId());
        }

        if (dto.isMatriculePresent()) {
            String matricule = normaliserObligatoire(
                    dto.getMatricule(),
                    "Le matricule"
            );

            matricule = normaliserMatricule(matricule);

            if (vehiculeRepository.existsByMatriculeAndIdNot(matricule, id)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Un autre véhicule possède déjà ce matricule."
                );
            }

            vehicule.setMatricule(matricule);
        }

        if (dto.isMarquePresent()) {
            vehicule.setMarque(
                    normaliserObligatoire(dto.getMarque(), "La marque")
            );
        }

        if (dto.isGenrePresent()) {
            vehicule.setGenre(
                    normaliserObligatoire(dto.getGenre(), "Le genre")
            );
        }

        if (dto.isModeAcquisitionPresent()) {
            if (dto.getModeAcquisition() == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Le mode d'acquisition ne peut pas être vide."
                );
            }
            vehicule.setModeAcquisition(dto.getModeAcquisition());
        }

        if (dto.isCategoriePresent()) {
            if (dto.getCategorie() == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "La catégorie ne peut pas être vide."
                );
            }
            vehicule.setCategorie(dto.getCategorie());
        }

        if (dto.isCarburantPresent()) {
            verifierCarburant(dto.getCarburant());
            vehicule.setCarburant(normaliserOptionnel(dto.getCarburant()));
        }

        if (dto.isStatutPresent()) {
            if (dto.getStatut() == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Le statut ne peut pas être vide."
                );
            }
            vehicule.setStatut(dto.getStatut());
        }

        if (dto.isKilometragePresent()) {
            verifierKilometrage(dto.getKilometrage());
            vehicule.setKilometrage(dto.getKilometrage());
        }

        if (dto.isNombrePlacesPresent()) {
            verifierNombrePlaces(dto.getNombrePlaces());
            vehicule.setNombrePlaces(dto.getNombrePlaces());
        }

        if (dto.isDateMiseEnServicePresent()) {
            vehicule.setDateMiseEnService(dto.getDateMiseEnService());
        }

        if (dto.isExMarcheLocationPresent()) {
            vehicule.setExMarcheLocation(
                    normaliserOptionnel(dto.getExMarcheLocation())
            );
        }

        if (dto.isMarcheLocationPresent()) {
            vehicule.setMarcheLocation(
                    normaliserOptionnel(dto.getMarcheLocation())
            );
        }

        if (dto.isDateFinLocationPresent()) {
            vehicule.setDateFinLocation(dto.getDateFinLocation());
        }

        if (dto.isCarteCarburantPresent()) {
            vehicule.setCarteCarburant(
                    normaliserOptionnel(dto.getCarteCarburant())
            );
        }

        if (dto.isUtilisationPresent()) {
            vehicule.setUtilisation(
                    normaliserOptionnel(dto.getUtilisation())
            );
        }

        if (dto.isOriginePresent()) {
            vehicule.setOrigine(
                    normaliserOptionnel(dto.getOrigine())
            );
        }

        if (dto.isGpsPresent()) {
            if (dto.getGps() == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "La valeur GPS ne peut pas être vide."
                );
            }
            vehicule.setGps(dto.getGps());
        }

        verifierDates(
                vehicule.getDateMiseEnService(),
                vehicule.getDateFinLocation()
        );

        vehiculeRepository.save(vehicule);

        return findOne(vehicule.getId());
    }

    // =========================================================
    // SUPPRIMER UN VÉHICULE
    // =========================================================

    public void remove(String id) {

        Utilisateur utilisateur = getUtilisateurConnecte();
        verifierAccesModule(utilisateur);

        Vehicule vehicule = vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Véhicule introuvable."
                ));

        verifierAccesVehicule(utilisateur, vehicule);

        if (attributionRepository.existsByVehiculeId(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ce véhicule a un historique d'attributions : "
                            + "passez-le au statut « En arrêt » au lieu de le supprimer."
            );
        }

        vehiculeRepository.delete(vehicule);
    }

    // =========================================================
    // VALIDATIONS ET NORMALISATION
    // =========================================================

    private String normaliserMatricule(String matricule) {

        return normaliserObligatoire(matricule, "Le matricule")
                .toUpperCase(Locale.ROOT);
    }

    private String normaliserObligatoire(String valeur, String champ) {

        if (valeur == null || valeur.trim().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    champ + " est obligatoire."
            );
        }

        return valeur.trim();
    }

    private String normaliserOptionnel(String valeur) {

        if (valeur == null || valeur.trim().isEmpty()) {
            return null;
        }

        return valeur.trim();
    }

    private void verifierDates(
            LocalDate dateMiseEnService,
            LocalDate dateFinLocation
    ) {

        if (dateMiseEnService != null
                && dateFinLocation != null
                && dateFinLocation.isBefore(dateMiseEnService)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La date de fin de location ne peut pas précéder "
                            + "la date de mise en service."
            );
        }
    }

    private void verifierCarburant(String carburant) {

        if (carburant != null
                && !carburant.isBlank()
                && !Set.of("Diesel", "Essence", "Electrique", "Hybride")
                .contains(carburant.trim())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Type de carburant invalide."
            );
        }
    }

    private void verifierKilometrage(Integer kilometrage) {

        if (kilometrage != null
                && (kilometrage < 0 || kilometrage > 9999999)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Le kilométrage doit être compris entre 0 et 9999999."
            );
        }
    }

    private void verifierNombrePlaces(Integer nombrePlaces) {

        if (nombrePlaces != null
                && (nombrePlaces < 1 || nombrePlaces > 99)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Le nombre de places doit être compris entre 1 et 99."
            );
        }
    }

    // =========================================================
    // CONVERSION ENTITY -> DTO
    // =========================================================

    private VehiculeResponseDto toResponse(Vehicule vehicule) {

        Localite localite = vehicule.getLocalite();

        VehiculeResponseDto.LocaliteResumeDto localiteDto = null;

        if (localite != null) {
            localiteDto = new VehiculeResponseDto.LocaliteResumeDto(
                    localite.getId(),
                    localite.getCode(),
                    localite.getNom()
            );
        }

        return new VehiculeResponseDto(
                vehicule.getId(),
                vehicule.getMatricule(),
                vehicule.getMarque(),
                vehicule.getGenre(),
                vehicule.getCategorie(),
                vehicule.getCarburant(),
                vehicule.getModeAcquisition(),
                vehicule.getDateMiseEnService(),
                vehicule.getExMarcheLocation(),
                vehicule.getMarcheLocation(),
                vehicule.getDateFinLocation(),
                vehicule.getCarteCarburant(),
                vehicule.getGps(),
                vehicule.getStatut(),
                vehicule.getUtilisation(),
                vehicule.getOrigine(),
                vehicule.getKilometrage(),
                vehicule.getNombrePlaces(),
                localiteDto,
                vehicule.getCreatedAt(),
                vehicule.getUpdatedAt()
        );
    }
}
