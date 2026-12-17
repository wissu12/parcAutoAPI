package ma.srmbk.parc_auto.service;

import ma.srmbk.parc_auto.entity.enums.TypeEtat;

import ma.srmbk.parc_auto.repository.DommageRepository;

import ma.srmbk.parc_auto.repository.EtatVehiculeRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Subquery;

import ma.srmbk.parc_auto.dto.AbsenceDto;
import ma.srmbk.parc_auto.dto.AccepterDemandeDto;
import ma.srmbk.parc_auto.dto.CompteursDemandesDto;
import ma.srmbk.parc_auto.dto.CompteursHistoriqueDto;
import ma.srmbk.parc_auto.dto.CreateDemandeDto;
import ma.srmbk.parc_auto.dto.DecisionDemandeDto;
import ma.srmbk.parc_auto.dto.DemandeResponseDto;
import ma.srmbk.parc_auto.dto.ListDemandesDto;
import ma.srmbk.parc_auto.dto.PageDemandeResponseDto;
import ma.srmbk.parc_auto.dto.ProfilValidationDto;
import ma.srmbk.parc_auto.dto.VehiculeDisponibleDto;
import ma.srmbk.parc_auto.entity.Attribution;
import ma.srmbk.parc_auto.entity.Demande;
import ma.srmbk.parc_auto.entity.Entite;
import ma.srmbk.parc_auto.entity.Localite;
import ma.srmbk.parc_auto.entity.Utilisateur;
import ma.srmbk.parc_auto.entity.Validation;
import ma.srmbk.parc_auto.entity.Vehicule;
import ma.srmbk.parc_auto.entity.enums.DecisionValidation;
import ma.srmbk.parc_auto.entity.enums.EtapeValidation;
import ma.srmbk.parc_auto.entity.enums.Role;
import ma.srmbk.parc_auto.entity.enums.StatutDemande;
import ma.srmbk.parc_auto.entity.enums.StatutVehicule;
import ma.srmbk.parc_auto.repository.AttributionRepository;
import ma.srmbk.parc_auto.repository.DemandeRepository;
import ma.srmbk.parc_auto.repository.EntiteRepository;
import ma.srmbk.parc_auto.repository.LocaliteRepository;
import ma.srmbk.parc_auto.repository.UtilisateurRepository;
import ma.srmbk.parc_auto.repository.ValidationRepository;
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

import java.text.Normalizer;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Gestion des demandes de véhicule :
 * 1. L'agent demande        -> EN_ATTENTE_N1 (validation N1 confiée au responsable)
 * 2. Le responsable décide  -> EN_ATTENTE_PARC ou REFUSEE
 * 3. Le gestionnaire traite -> ACCEPTEE (attribution d'un véhicule) ou REFUSEE
 * L'agent peut annuler tant que la demande est en attente.
 * Responsable absent : niveau supérieur, ou à défaut gestionnaire de la localité.
 */
@Service
@Transactional
public class DemandeService {

    private static final Set<StatutDemande> STATUTS_EN_ATTENTE = Set.of(
            StatutDemande.EN_ATTENTE_N1,
            StatutDemande.EN_ATTENTE_PARC
    );

    // Statuts pour lesquels le véhicule attribué est réservé sur la période
    private static final Set<StatutDemande> STATUTS_ATTRIBUTION_ACTIVE = Set.of(
            StatutDemande.ACCEPTEE,
            StatutDemande.EN_COURS,
            StatutDemande.RETOUR_SAISI
    );

    // Statuts de véhicule pouvant recevoir une attribution (chevauchement contrôlé à part)
    private static final Set<StatutVehicule> STATUTS_VEHICULE_ATTRIBUABLES = Set.of(
            StatutVehicule.EN_CIRCULATION,
            StatutVehicule.EN_MISSION
    );

    // « Mes demandes » : onglets En cours / Historique
    private static final Set<StatutDemande> STATUTS_ACTIFS = Set.of(
            StatutDemande.EN_ATTENTE_N1,
            StatutDemande.EN_ATTENTE_PARC,
            StatutDemande.ACCEPTEE,
            StatutDemande.EN_COURS,
            StatutDemande.RETOUR_SAISI
    );

    private static final Set<StatutDemande> STATUTS_HISTORIQUE = Set.of(
            StatutDemande.CLOTUREE,
            StatutDemande.REFUSEE,
            StatutDemande.ANNULEE
    );

    private static final int ORDRE_N1 = 1;
    private static final int ORDRE_PARC = 2;

    private final DemandeRepository demandeRepository;
    private final ValidationRepository validationRepository;
    private final AttributionRepository attributionRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final EntiteRepository entiteRepository;
    private final LocaliteRepository localiteRepository;
    private final VehiculeRepository vehiculeRepository;
    private final EtatVehiculeRepository etatRepository;
    private final DommageRepository dommageRepository;
    private final EntityManager entityManager;

    public DemandeService(
            DemandeRepository demandeRepository,
            ValidationRepository validationRepository,
            AttributionRepository attributionRepository,
            UtilisateurRepository utilisateurRepository,
            EntiteRepository entiteRepository,
            LocaliteRepository localiteRepository,
            VehiculeRepository vehiculeRepository,
            EtatVehiculeRepository etatRepository,
            DommageRepository dommageRepository,
            EntityManager entityManager
    ) {
        this.demandeRepository = demandeRepository;
        this.validationRepository = validationRepository;
        this.attributionRepository = attributionRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.entiteRepository = entiteRepository;
        this.localiteRepository = localiteRepository;
        this.vehiculeRepository = vehiculeRepository;
        this.etatRepository = etatRepository;
        this.dommageRepository = dommageRepository;
        this.entityManager = entityManager;
    }

    // =========================================================
    // ESPACE AGENT
    // =========================================================

    public DemandeResponseDto create(CreateDemandeDto dto) {

        Utilisateur agent = getUtilisateurConnecte();

        if (agent.getEntiteId() == null || agent.getEntite() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Votre affectation (direction / service) n'est pas renseignée. "
                            + "Complétez votre profil ou contactez l'administrateur."
            );
        }

        Entite entite = agent.getEntite();
        Localite localite = entite.getLocalite();

        if (localite == null) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Votre entité n'est rattachée à aucune localité."
            );
        }

        verifierDates(dto.dateDepart(), dto.dateRetourPrevue());

        Destinataire destinataire = resoudreValidateurN1(entite, agent.getId(), localite);

        Demande demande = new Demande();
        demande.setNumeroSuivi(genererNumeroSuivi());
        demande.setAgentId(agent.getId());
        demande.setEntiteId(entite.getId());
        demande.setLocaliteId(localite.getId());
        demande.setMotif(normaliserObligatoire(dto.motif(), "Le motif"));
        demande.setDestination(normaliserObligatoire(dto.destination(), "La destination"));
        demande.setDateDepart(dto.dateDepart());
        demande.setDateRetourPrevue(dto.dateRetourPrevue());
        demande.setNombrePassagers(dto.nombrePassagers() != null ? dto.nombrePassagers() : 1);
        demande.setTypeVehiculeSouhaite(normaliserOptionnel(dto.typeVehiculeSouhaite()));
        demande.setStatut(StatutDemande.EN_ATTENTE_N1);

        demande = demandeRepository.save(demande);

        Validation validation = new Validation();
        validation.setDemandeId(demande.getId());
        validation.setEtape(EtapeValidation.N1);
        validation.setOrdre(ORDRE_N1);
        validation.setValidateurId(destinataire.validateur().getId());
        validation.setDecision(DecisionValidation.EN_ATTENTE);
        validation.setRedirigee(destinataire.redirigee());
        validationRepository.save(validation);

        return recharger(demande.getId(), agent);
    }

    @Transactional(readOnly = true)
    public PageDemandeResponseDto mesDemandes(ListDemandesDto filtre) {

        Utilisateur agent = getUtilisateurConnecte();

        Specification<Demande> specification =
                (root, query, cb) -> cb.equal(root.get("agentId"), agent.getId());

        if (filtre.getStatut() != null) {
            specification = specification.and(statutEgal(filtre.getStatut()));
        }

        if ("en-cours".equals(filtre.getVue())) {
            specification = specification.and(
                    (root, query, cb) -> root.get("statut").in(STATUTS_ACTIFS));
        } else if ("historique".equals(filtre.getVue())) {
            specification = specification.and(
                    (root, query, cb) -> root.get("statut").in(STATUTS_HISTORIQUE));
        }

        specification = specification.and(recherche(filtre.getSearch(), false));

        return paginer(specification, filtre, agent);
    }

    @Transactional(readOnly = true)
    public DemandeResponseDto findOne(String id) {

        Utilisateur utilisateur = getUtilisateurConnecte();
        Demande demande = getDemande(id);

        verifierAccesLecture(utilisateur, demande);

        return toResponse(demande, utilisateur, true);
    }

    public DemandeResponseDto annuler(String id) {

        Utilisateur agent = getUtilisateurConnecte();
        Demande demande = getDemande(id);

        if (!demande.getAgentId().equals(agent.getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Demande introuvable.");
        }

        if (!STATUTS_EN_ATTENTE.contains(demande.getStatut())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "La demande ne peut être annulée que tant qu'elle est en attente."
            );
        }

        demande.setStatut(StatutDemande.ANNULEE);
        demande.setDateAnnulation(LocalDateTime.now());
        demandeRepository.save(demande);

        return recharger(demande.getId(), agent);
    }

    /** Genres de véhicule présents dans le parc, sans doublon (casse/accents ignorés). */
    @Transactional(readOnly = true)
    public List<String> typesVehicule() {

        java.util.Map<String, String> parCle = new java.util.TreeMap<>();

        for (String genre : vehiculeRepository.findDistinctGenres()) {
            String libelle = normaliserOptionnel(genre);
            if (libelle != null) {
                parCle.putIfAbsent(cleType(libelle), libelle);
            }
        }

        return parCle.values().stream()
                .sorted(java.text.Collator.getInstance(Locale.FRENCH))
                .toList();
    }

    @Transactional(readOnly = true)
    public CompteursDemandesDto compteurs() {

        String agentId = getUtilisateurConnecte().getId();

        long missionsAFaire = demandeRepository.countByAgentIdAndStatutIn(
                agentId, Set.of(StatutDemande.ACCEPTEE, StatutDemande.EN_COURS));

        long enCours = demandeRepository.countByAgentIdAndStatutIn(agentId, STATUTS_EN_ATTENTE);

        long validees = demandeRepository.countByAgentIdAndStatutIn(
                agentId,
                Set.of(StatutDemande.ACCEPTEE, StatutDemande.EN_COURS,
                        StatutDemande.RETOUR_SAISI, StatutDemande.CLOTUREE));

        long refusees = demandeRepository.countByAgentIdAndStatutIn(
                agentId, Set.of(StatutDemande.REFUSEE));

        return new CompteursDemandesDto(missionsAFaire, enCours, validees, refusees);
    }

    // =========================================================
    // RESPONSABLE D'ENTITÉ
    // =========================================================

    @Transactional(readOnly = true)
    public ProfilValidationDto profilValidation() {

        Utilisateur utilisateur = getUtilisateurConnecte();

        List<DemandeResponseDto.EntiteResumeDto> entites = entiteRepository
                .findByResponsableId(utilisateur.getId())
                .stream()
                .map(e -> new DemandeResponseDto.EntiteResumeDto(e.getId(), e.getNom()))
                .toList();

        long aValider = validationRepository.findEnAttentePourValidateur(
                utilisateur.getId(),
                EtapeValidation.N1,
                DecisionValidation.EN_ATTENTE,
                StatutDemande.EN_ATTENTE_N1
        ).size();

        return new ProfilValidationDto(
                !entites.isEmpty(),
                Boolean.TRUE.equals(utilisateur.getAbsent()),
                entites,
                aValider
        );
    }

    @Transactional(readOnly = true)
    public PageDemandeResponseDto aValider(ListDemandesDto filtre) {

        Utilisateur validateur = getUtilisateurConnecte();

        Specification<Demande> specification = statutEgal(StatutDemande.EN_ATTENTE_N1)
                .and(n1EnAttentePour(validateur.getId()))
                .and(recherche(filtre.getSearch(), true));

        return paginer(specification, filtre, validateur);
    }

    public DemandeResponseDto valider(String id, DecisionDemandeDto dto) {

        Utilisateur validateur = getUtilisateurConnecte();
        Demande demande = getDemande(id);

        if (demande.getStatut() != StatutDemande.EN_ATTENTE_N1) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cette demande n'est plus en attente de validation."
            );
        }

        Validation n1 = getValidationN1EnAttente(demande, validateur);

        n1.setDecision(DecisionValidation.VALIDEE);
        n1.setCommentaire(normaliserOptionnel(dto != null ? dto.commentaire() : null));
        n1.setDateDecision(LocalDateTime.now());
        validationRepository.save(n1);

        demande.setStatut(StatutDemande.EN_ATTENTE_PARC);
        demandeRepository.save(demande);

        return recharger(demande.getId(), validateur);
    }

    public DemandeResponseDto refuser(String id, DecisionDemandeDto dto) {

        Utilisateur utilisateur = getUtilisateurConnecte();
        Demande demande = getDemande(id);

        String commentaire = normaliserOptionnel(dto != null ? dto.commentaire() : null);

        if (commentaire == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Un commentaire est obligatoire pour refuser une demande."
            );
        }

        LocalDateTime maintenant = LocalDateTime.now();

        if (demande.getStatut() == StatutDemande.EN_ATTENTE_N1) {

            Validation n1 = getValidationN1EnAttente(demande, utilisateur);
            n1.setDecision(DecisionValidation.REFUSEE);
            n1.setCommentaire(commentaire);
            n1.setDateDecision(maintenant);
            validationRepository.save(n1);

        } else if (demande.getStatut() == StatutDemande.EN_ATTENTE_PARC) {

            verifierGestionnaireDeLaDemande(utilisateur, demande);

            Validation parc = new Validation();
            parc.setDemandeId(demande.getId());
            parc.setEtape(EtapeValidation.PARC);
            parc.setOrdre(ORDRE_PARC);
            parc.setValidateurId(utilisateur.getId());
            parc.setDecision(DecisionValidation.REFUSEE);
            parc.setCommentaire(commentaire);
            parc.setDateDecision(maintenant);
            validationRepository.save(parc);

        } else {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cette demande n'est plus en attente : elle ne peut pas être refusée."
            );
        }

        demande.setStatut(StatutDemande.REFUSEE);
        demandeRepository.save(demande);

        return recharger(demande.getId(), utilisateur);
    }

    public ProfilValidationDto changerAbsence(AbsenceDto dto) {

        Utilisateur utilisateur = getUtilisateurConnecte();

        if (!entiteRepository.existsByResponsableId(utilisateur.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Seul un responsable d'entité peut déclarer une absence."
            );
        }

        boolean absent = Boolean.TRUE.equals(dto.absent());
        utilisateur.setAbsent(absent);
        utilisateurRepository.save(utilisateur);

        // En partant : rediriger ses demandes en attente
        if (absent) {
            List<Validation> enAttente = validationRepository.findEnAttentePourValidateur(
                    utilisateur.getId(),
                    EtapeValidation.N1,
                    DecisionValidation.EN_ATTENTE,
                    StatutDemande.EN_ATTENTE_N1
            );

            for (Validation validation : enAttente) {
                Demande demande = validation.getDemande();

                Destinataire destinataire = resoudreValidateurN1(
                        demande.getEntite(),
                        demande.getAgentId(),
                        demande.getLocalite()
                );

                validation.setValidateurId(destinataire.validateur().getId());
                validation.setRedirigee(true);
                validationRepository.save(validation);
            }
        }

        entityManager.flush();
        entityManager.clear();

        return profilValidation();
    }

    // =========================================================
    // ESPACE GESTIONNAIRE
    // =========================================================

    @Transactional(readOnly = true)
    public PageDemandeResponseDto aTraiter(ListDemandesDto filtre) {

        Utilisateur gestionnaire = getUtilisateurConnecte();
        verifierRoleGestionnaire(gestionnaire);

        Specification<Demande> specification;

        if (gestionnaire.getRole() == Role.ADMIN) {
            specification = statutEgal(StatutDemande.EN_ATTENTE_PARC);
        } else {
            Set<String> localiteIds = getLocaliteIdsGestionnaire(gestionnaire);

            Specification<Demande> dansMesLocalites =
                    (root, query, cb) -> root.get("localiteId").in(localiteIds);

            Specification<Demande> enAttenteParc =
                    statutEgal(StatutDemande.EN_ATTENTE_PARC).and(dansMesLocalites);

            Specification<Demande> redirigeesVersMoi =
                    statutEgal(StatutDemande.EN_ATTENTE_N1)
                            .and(n1EnAttentePour(gestionnaire.getId()));

            specification = enAttenteParc.or(redirigeesVersMoi);
        }

        specification = specification.and(recherche(filtre.getSearch(), true));

        return paginer(specification, filtre, gestionnaire);
    }

    /**
     * Historique des traitements : demandes sur lesquelles l'utilisateur a pris
     * une décision — responsable (validée / refusée) ou gestionnaire (acceptée
     * avec véhicule / refusée) —, avec le circuit. L'admin voit toutes les décisions.
     */
    @Transactional(readOnly = true)
    public PageDemandeResponseDto historiqueTraitement(ListDemandesDto filtre) {

        Utilisateur utilisateur = getUtilisateurConnecte();

        Specification<Demande> specification = traiteesPar(utilisateur, null);

        if (filtre.getStatut() != null) {
            specification = specification.and(statutEgal(filtre.getStatut()));
        }

        specification = specification.and(recherche(filtre.getSearch(), true));

        return paginer(specification, filtre, utilisateur, true);
    }

    @Transactional(readOnly = true)
    public CompteursHistoriqueDto compteursHistorique() {

        Utilisateur utilisateur = getUtilisateurConnecte();

        Specification<Demande> base = traiteesPar(utilisateur, null);

        return new CompteursHistoriqueDto(
                demandeRepository.count(base),
                demandeRepository.count(traiteesPar(utilisateur, DecisionValidation.VALIDEE)),
                demandeRepository.count(traiteesPar(utilisateur, DecisionValidation.REFUSEE)),
                demandeRepository.count(base.and(statutEgal(StatutDemande.EN_COURS))),
                demandeRepository.count(base.and(statutEgal(StatutDemande.CLOTUREE)))
        );
    }

    /**
     * Demandes portant une décision de l'utilisateur (toutes étapes) ;
     * pour l'admin, une décision de quiconque. decision = null : validée ou refusée.
     */
    private Specification<Demande> traiteesPar(Utilisateur utilisateur, DecisionValidation decision) {

        boolean admin = utilisateur.getRole() == Role.ADMIN;

        return (root, query, cb) -> {
            Subquery<String> sous = query.subquery(String.class);
            var v = sous.from(Validation.class);

            List<Predicate> criteres = new ArrayList<>();
            criteres.add(cb.equal(v.get("demandeId"), root.get("id")));
            criteres.add(decision != null
                    ? cb.equal(v.get("decision"), decision)
                    : cb.notEqual(v.get("decision"), DecisionValidation.EN_ATTENTE));

            if (!admin) {
                criteres.add(cb.equal(v.get("validateurId"), utilisateur.getId()));
            }

            sous.select(v.get("demandeId")).where(criteres.toArray(new Predicate[0]));
            return cb.exists(sous);
        };
    }

    @Transactional(readOnly = true)
    public List<VehiculeDisponibleDto> vehiculesDisponibles(String id, String search) {

        Utilisateur gestionnaire = getUtilisateurConnecte();
        Demande demande = getDemande(id);

        verifierPeutTraiter(gestionnaire, demande);

        Specification<Vehicule> specification = (root, query, cb) -> cb.and(
                cb.equal(root.get("localiteId"), demande.getLocaliteId()),
                root.get("statut").in(STATUTS_VEHICULE_ATTRIBUABLES)
        );

        if (search != null && !search.isBlank()) {
            String motif = "%" + search.trim().toLowerCase(Locale.ROOT) + "%";

            specification = specification.and((root, query, cb) -> cb.or(
                    cb.like(cb.lower(root.get("matricule")), motif),
                    cb.like(cb.lower(root.get("marque")), motif),
                    cb.like(cb.lower(root.get("genre")), motif)
            ));
        }

        return vehiculeRepository.findAll(specification)
                .stream()
                .filter(vehicule -> !vehiculeOccupe(vehicule.getId(), demande))
                .map(vehicule -> toVehiculeDisponible(vehicule, demande))
                .sorted(Comparator
                        .comparing(VehiculeDisponibleDto::typeSouhaite).reversed()
                        .thenComparing(VehiculeDisponibleDto::placesInsuffisantes)
                        .thenComparing(VehiculeDisponibleDto::matricule))
                .toList();
    }

    public DemandeResponseDto accepter(String id, AccepterDemandeDto dto) {

        Utilisateur gestionnaire = getUtilisateurConnecte();
        Demande demande = getDemande(id);

        verifierPeutTraiter(gestionnaire, demande);

        Vehicule vehicule = vehiculeRepository.findById(dto.vehiculeId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Véhicule introuvable."));

        if (!vehicule.getLocaliteId().equals(demande.getLocaliteId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Le véhicule doit appartenir à la localité de la demande."
            );
        }

        if (!STATUTS_VEHICULE_ATTRIBUABLES.contains(vehicule.getStatut())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ce véhicule n'est pas disponible (statut : " + vehicule.getStatut() + ")."
            );
        }

        if (vehiculeOccupe(vehicule.getId(), demande)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ce véhicule est déjà attribué sur cette période."
            );
        }

        LocalDateTime maintenant = LocalDateTime.now();

        // Demande redirigée au gestionnaire dès l'étape N1 : il la valide en même temps
        if (demande.getStatut() == StatutDemande.EN_ATTENTE_N1) {
            Validation n1 = getValidationN1EnAttente(demande, gestionnaire);
            n1.setDecision(DecisionValidation.VALIDEE);
            n1.setDateDecision(maintenant);
            validationRepository.save(n1);
        }

        Validation parc = new Validation();
        parc.setDemandeId(demande.getId());
        parc.setEtape(EtapeValidation.PARC);
        parc.setOrdre(ORDRE_PARC);
        parc.setValidateurId(gestionnaire.getId());
        parc.setDecision(DecisionValidation.VALIDEE);
        parc.setCommentaire(normaliserOptionnel(dto.commentaire()));
        parc.setDateDecision(maintenant);
        validationRepository.save(parc);

        Attribution attribution = new Attribution();
        attribution.setDemandeId(demande.getId());
        attribution.setVehiculeId(vehicule.getId());
        attribution.setGestionnaireId(gestionnaire.getId());
        attributionRepository.save(attribution);

        demande.setStatut(StatutDemande.ACCEPTEE);
        demandeRepository.save(demande);

        return recharger(demande.getId(), gestionnaire);
    }

    // =========================================================
    // CIRCUIT DE VALIDATION
    // =========================================================

    private record Destinataire(Utilisateur validateur, boolean redirigee) {
    }

    /**
     * Responsable de l'entité ; s'il est absent (ou si c'est l'agent lui-même),
     * on remonte au parent ; à défaut, gestionnaire de la localité.
     */
    private Destinataire resoudreValidateurN1(Entite entiteDepart, String agentId, Localite localite) {

        boolean redirigee = false;
        Set<String> parcourues = new HashSet<>();
        Entite courante = entiteDepart;

        while (courante != null && parcourues.add(courante.getId())) {

            Utilisateur responsable = courante.getResponsable();

            if (responsable != null
                    && Boolean.TRUE.equals(responsable.getActif())
                    && !responsable.getId().equals(agentId)) {

                if (Boolean.TRUE.equals(responsable.getAbsent())) {
                    redirigee = true;
                } else {
                    return new Destinataire(responsable, redirigee);
                }
            }

            courante = courante.getParent();
        }

        Utilisateur gestionnaire = localite != null ? localite.getGestionnaire() : null;

        if (gestionnaire == null || !Boolean.TRUE.equals(gestionnaire.getActif())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Aucun validateur disponible : ni responsable présent, "
                            + "ni gestionnaire actif pour la localité."
            );
        }

        return new Destinataire(gestionnaire, true);
    }

    private Validation getValidationN1EnAttente(Demande demande, Utilisateur utilisateur) {

        Validation n1 = validationRepository
                .findFirstByDemandeIdAndEtapeAndDecision(
                        demande.getId(), EtapeValidation.N1, DecisionValidation.EN_ATTENTE)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.CONFLICT, "Aucune validation en attente pour cette demande."));

        if (!n1.getValidateurId().equals(utilisateur.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Cette demande n'est pas à votre validation.");
        }

        return n1;
    }

    private void verifierPeutTraiter(Utilisateur utilisateur, Demande demande) {

        if (demande.getStatut() == StatutDemande.EN_ATTENTE_PARC) {
            verifierGestionnaireDeLaDemande(utilisateur, demande);
            return;
        }

        if (demande.getStatut() == StatutDemande.EN_ATTENTE_N1) {
            verifierRoleGestionnaire(utilisateur);
            getValidationN1EnAttente(demande, utilisateur);
            return;
        }

        throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Cette demande n'est pas en attente d'attribution.");
    }

    private boolean vehiculeOccupe(String vehiculeId, Demande demande) {
        return demandeRepository.compterAttributionsChevauchantes(
                vehiculeId,
                demande.getId(),
                STATUTS_ATTRIBUTION_ACTIVE,
                demande.getDateDepart(),
                demande.getDateRetourPrevue()
        ) > 0;
    }

    // =========================================================
    // DROITS D'ACCÈS
    // =========================================================

    private Utilisateur getUtilisateurConnecte() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()
                || authentication.getName() == null
                || authentication.getName().equals("anonymousUser")) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Authentification obligatoire.");
        }

        Utilisateur utilisateur = utilisateurRepository
                .findByMatricule(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Utilisateur connecté introuvable."));

        if (!Boolean.TRUE.equals(utilisateur.getActif())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Votre compte est désactivé.");
        }

        return utilisateur;
    }

    private void verifierRoleGestionnaire(Utilisateur utilisateur) {
        if (utilisateur.getRole() != Role.GESTIONNAIRE && utilisateur.getRole() != Role.ADMIN) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Action réservée au gestionnaire du parc.");
        }
    }

    private Set<String> getLocaliteIdsGestionnaire(Utilisateur gestionnaire) {
        return localiteRepository
                .findByGestionnaireIdOrderByNomAsc(gestionnaire.getId())
                .stream()
                .map(Localite::getId)
                .collect(Collectors.toSet());
    }

    private boolean estGestionnaireDeLaLocalite(Utilisateur utilisateur, String localiteId) {
        if (utilisateur.getRole() == Role.ADMIN) {
            return true;
        }
        return utilisateur.getRole() == Role.GESTIONNAIRE
                && getLocaliteIdsGestionnaire(utilisateur).contains(localiteId);
    }

    private void verifierGestionnaireDeLaDemande(Utilisateur utilisateur, Demande demande) {
        verifierRoleGestionnaire(utilisateur);
        if (!estGestionnaireDeLaLocalite(utilisateur, demande.getLocaliteId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Cette demande ne relève pas de votre localité.");
        }
    }

    /** Lecture : l'auteur, un validateur du circuit, le gestionnaire de la localité ou l'admin. */
    private void verifierAccesLecture(Utilisateur utilisateur, Demande demande) {

        if (demande.getAgentId().equals(utilisateur.getId())
                || estGestionnaireDeLaLocalite(utilisateur, demande.getLocaliteId())) {
            return;
        }

        boolean validateur = validationRepository
                .findByDemandeIdOrderByOrdreAscCreatedAtAsc(demande.getId())
                .stream()
                .anyMatch(v -> v.getValidateurId().equals(utilisateur.getId()));

        if (!validateur) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Demande introuvable.");
        }
    }

    // =========================================================
    // RECHERCHE ET PAGINATION
    // =========================================================

    private Specification<Demande> statutEgal(StatutDemande statut) {
        return (root, query, cb) -> cb.equal(root.get("statut"), statut);
    }

    /** La demande a une validation N1 en attente confiée à cet utilisateur. */
    private Specification<Demande> n1EnAttentePour(String validateurId) {
        return (root, query, cb) -> {
            Subquery<String> sous = query.subquery(String.class);
            var v = sous.from(Validation.class);

            sous.select(v.get("demandeId")).where(
                    cb.equal(v.get("demandeId"), root.get("id")),
                    cb.equal(v.get("validateurId"), validateurId),
                    cb.equal(v.get("etape"), EtapeValidation.N1),
                    cb.equal(v.get("decision"), DecisionValidation.EN_ATTENTE)
            );

            return cb.exists(sous);
        };
    }

    /** Recherche par numéro, motif, destination ; et par matricule/nom de l'agent si demandé. */
    private Specification<Demande> recherche(String search, boolean inclureAgent) {

        if (search == null || search.isBlank()) {
            return (root, query, cb) -> cb.conjunction();
        }

        String motif = "%" + search.trim().toLowerCase(Locale.ROOT) + "%";

        return (root, query, cb) -> {
            List<Predicate> criteres = new ArrayList<>(List.of(
                    cb.like(cb.lower(root.get("numeroSuivi")), motif),
                    cb.like(cb.lower(root.get("motif")), motif),
                    cb.like(cb.lower(root.get("destination")), motif)
            ));

            if (inclureAgent) {
                Join<Demande, Utilisateur> agent = root.join("agent", JoinType.LEFT);
                criteres.add(cb.like(cb.lower(agent.get("matricule")), motif));
                criteres.add(cb.like(cb.lower(agent.get("nom")), motif));
                criteres.add(cb.like(cb.lower(agent.get("prenom")), motif));
            }

            return cb.or(criteres.toArray(new Predicate[0]));
        };
    }

    private PageDemandeResponseDto paginer(
            Specification<Demande> specification,
            ListDemandesDto filtre,
            Utilisateur utilisateur
    ) {
        return paginer(specification, filtre, utilisateur, false);
    }

    /** details = true : chaque demande porte son circuit de validation. */
    private PageDemandeResponseDto paginer(
            Specification<Demande> specification,
            ListDemandesDto filtre,
            Utilisateur utilisateur,
            boolean details
    ) {
        int page = filtre.getPage() != null ? filtre.getPage() : 1;
        int limit = filtre.getLimit() != null ? filtre.getLimit() : 20;

        if (page < 1 || limit < 1 || limit > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Paramètres de pagination invalides.");
        }

        String champ = filtre.getSortBy() != null ? filtre.getSortBy() : "createdAt";
        Sort.Direction direction = "asc".equalsIgnoreCase(filtre.getSortDir())
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;

        Sort tri = Sort.by(direction, champ);
        if (!champ.equals("createdAt")) {
            tri = tri.and(Sort.by(Sort.Direction.DESC, "createdAt"));
        }

        Pageable pageable = PageRequest.of(page - 1, limit, tri);

        Page<Demande> resultat = demandeRepository.findAll(specification, pageable);

        List<DemandeResponseDto> donnees = resultat.getContent()
                .stream()
                .map(demande -> toResponse(demande, utilisateur, details))
                .toList();

        return new PageDemandeResponseDto(
                donnees,
                resultat.getTotalElements(),
                page,
                limit,
                Math.max(1, resultat.getTotalPages())
        );
    }

    // =========================================================
    // CONVERSION
    // =========================================================

    /** Relit la demande après écriture pour renvoyer ses relations à jour. */
    private DemandeResponseDto recharger(String id, Utilisateur utilisateur) {

        entityManager.flush();
        entityManager.clear();

        Demande demande = getDemande(id);
        Utilisateur courant = utilisateurRepository.findById(utilisateur.getId())
                .orElse(utilisateur);

        return toResponse(demande, courant, true);
    }

    private Demande getDemande(String id) {
        return demandeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Demande introuvable."));
    }

    private DemandeResponseDto toResponse(Demande demande, Utilisateur utilisateur, boolean details) {

        List<Validation> validations = validationRepository
                .findByDemandeIdOrderByOrdreAscCreatedAtAsc(demande.getId());

        boolean redirigee = validations.stream()
                .anyMatch(v -> Boolean.TRUE.equals(v.getRedirigee()));

        String motifRefus = null;
        if (demande.getStatut() == StatutDemande.REFUSEE) {
            motifRefus = validations.stream()
                    .filter(v -> v.getDecision() == DecisionValidation.REFUSEE)
                    .map(Validation::getCommentaire)
                    .findFirst()
                    .orElse(null);
        }

        DemandeResponseDto.UtilisateurResumeDto validateurEnAttente = null;
        if (demande.getStatut() == StatutDemande.EN_ATTENTE_N1) {
            validateurEnAttente = validations.stream()
                    .filter(v -> v.getEtape() == EtapeValidation.N1
                            && v.getDecision() == DecisionValidation.EN_ATTENTE)
                    .map(Validation::getValidateur)
                    .map(this::resume)
                    .findFirst()
                    .orElse(null);
        } else if (demande.getStatut() == StatutDemande.EN_ATTENTE_PARC
                && demande.getLocalite() != null) {
            validateurEnAttente = resume(demande.getLocalite().getGestionnaire());
        }

        boolean annulable = STATUTS_EN_ATTENTE.contains(demande.getStatut())
                && demande.getAgentId().equals(utilisateur.getId());

        Entite entite = demande.getEntite();
        Localite localite = demande.getLocalite();

        List<DemandeResponseDto.ValidationDto> circuit = null;
        if (details) {
            circuit = validations.stream()
                    .map(v -> new DemandeResponseDto.ValidationDto(
                            v.getId(),
                            v.getEtape(),
                            v.getOrdre(),
                            resume(v.getValidateur()),
                            v.getDecision(),
                            v.getCommentaire(),
                            v.getDateDecision(),
                            Boolean.TRUE.equals(v.getRedirigee())
                    ))
                    .toList();
        }

        return new DemandeResponseDto(
                demande.getId(),
                demande.getNumeroSuivi(),
                demande.getStatut(),
                demande.getMotif(),
                demande.getDestination(),
                demande.getDateDepart(),
                demande.getDateRetourPrevue(),
                demande.getNombrePassagers(),
                demande.getTypeVehiculeSouhaite(),
                resume(demande.getAgent()),
                entite != null
                        ? new DemandeResponseDto.EntiteResumeDto(entite.getId(), entite.getNom())
                        : null,
                localite != null
                        ? new DemandeResponseDto.LocaliteResumeDto(
                        localite.getId(), localite.getCode(), localite.getNom())
                        : null,
                validateurEnAttente,
                redirigee,
                motifRefus,
                annulable,
                toAttributionResume(demande.getAttribution()),
                problemeSignale(demande),
                circuit,
                demande.getDateAnnulation(),
                demande.getCreatedAt(),
                demande.getUpdatedAt()
        );
    }

    private static final Set<StatutDemande> STATUTS_VEHICULE_RECUPERE = Set.of(
            StatutDemande.EN_COURS, StatutDemande.RETOUR_SAISI, StatutDemande.CLOTUREE);

    /** EN_ATTENTE / RESOLU si l'agent a signalé un problème en récupérant le véhicule, sinon null. */
    private String problemeSignale(Demande demande) {

        if (!STATUTS_VEHICULE_RECUPERE.contains(demande.getStatut()) || demande.getAttribution() == null) {
            return null;
        }

        return etatRepository
                .findFirstByAttributionIdAndType(demande.getAttribution().getId(), TypeEtat.DEPART)
                .filter(depart -> dommageRepository.existsByEtatVehiculeId(depart.getId()))
                .map(depart -> depart.getDateVerification() == null ? "EN_ATTENTE" : "RESOLU")
                .orElse(null);
    }

    private DemandeResponseDto.UtilisateurResumeDto resume(Utilisateur utilisateur) {
        if (utilisateur == null) {
            return null;
        }
        return new DemandeResponseDto.UtilisateurResumeDto(
                utilisateur.getId(),
                utilisateur.getMatricule(),
                utilisateur.getNom(),
                utilisateur.getPrenom()
        );
    }

    private DemandeResponseDto.AttributionResumeDto toAttributionResume(Attribution attribution) {
        if (attribution == null) {
            return null;
        }

        Vehicule vehicule = attribution.getVehicule();

        return new DemandeResponseDto.AttributionResumeDto(
                attribution.getId(),
                attribution.getVehiculeId(),
                vehicule != null ? vehicule.getMatricule() : null,
                vehicule != null ? vehicule.getMarque() : null,
                vehicule != null ? vehicule.getGenre() : null,
                resume(attribution.getGestionnaire()),
                attribution.getDateAttribution(),
                attribution.getDateCloture()
        );
    }

    private VehiculeDisponibleDto toVehiculeDisponible(Vehicule vehicule, Demande demande) {

        String souhaite = demande.getTypeVehiculeSouhaite();
        boolean typeSouhaite = false;

        // Même type : genre identique (casse et accents ignorés), ou l'un contient l'autre
        if (souhaite != null && !souhaite.isBlank() && vehicule.getGenre() != null) {
            String type = cleType(souhaite);
            String genre = cleType(vehicule.getGenre());
            typeSouhaite = !genre.isEmpty()
                    && (genre.equals(type) || genre.contains(type) || type.contains(genre));
        }

        boolean placesInsuffisantes = vehicule.getNombrePlaces() != null
                && demande.getNombrePassagers() != null
                && vehicule.getNombrePlaces() < demande.getNombrePassagers();

        return new VehiculeDisponibleDto(
                vehicule.getId(),
                vehicule.getMatricule(),
                vehicule.getMarque(),
                vehicule.getGenre(),
                vehicule.getCategorie(),
                vehicule.getCarburant(),
                vehicule.getNombrePlaces(),
                vehicule.getKilometrage(),
                typeSouhaite,
                placesInsuffisantes
        );
    }

    /** « Pick-up » → « pickup », « Électrique » → « electrique ». */
    private String cleType(String valeur) {
        if (valeur == null) {
            return "";
        }
        return Normalizer.normalize(valeur, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]", "");
    }

    // =========================================================
    // RÈGLES DE SAISIE
    // =========================================================

    private void verifierDates(LocalDateTime depart, LocalDateTime retour) {

        if (depart.isBefore(LocalDateTime.now().minusMinutes(5))) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "La date de départ ne peut pas être dans le passé.");
        }

        if (!retour.isAfter(depart)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La date de retour prévue doit être postérieure à la date de départ.");
        }
    }

    /** Numéro de suivi : DEM-2026-00001, DEM-2026-00002… */
    private String genererNumeroSuivi() {

        String prefixe = "DEM-" + Year.now().getValue() + "-";

        Optional<Demande> derniere = demandeRepository
                .findTopByNumeroSuiviStartingWithOrderByNumeroSuiviDesc(prefixe);

        int suivant = 1;

        if (derniere.isPresent()) {
            String numero = derniere.get().getNumeroSuivi().substring(prefixe.length());
            try {
                suivant = Integer.parseInt(numero) + 1;
            } catch (NumberFormatException ignored) {
                suivant = (int) demandeRepository.count() + 1;
            }
        }

        String numeroSuivi = prefixe + String.format("%05d", suivant);

        while (demandeRepository.existsByNumeroSuivi(numeroSuivi)) {
            suivant++;
            numeroSuivi = prefixe + String.format("%05d", suivant);
        }

        return numeroSuivi;
    }

    private String normaliserObligatoire(String valeur, String libelle) {
        String normalisee = normaliserOptionnel(valeur);
        if (normalisee == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, libelle + " est obligatoire.");
        }
        return normalisee;
    }

    private String normaliserOptionnel(String valeur) {
        if (valeur == null) {
            return null;
        }
        String normalisee = valeur.trim().replaceAll("\\s+", " ");
        return normalisee.isEmpty() ? null : normalisee;
    }
}