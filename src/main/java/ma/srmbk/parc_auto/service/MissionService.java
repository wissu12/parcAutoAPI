package ma.srmbk.parc_auto.service;

import jakarta.persistence.EntityManager;
import ma.srmbk.parc_auto.dto.ControleEtatDto;
import ma.srmbk.parc_auto.dto.ControleRetourDto;
import ma.srmbk.parc_auto.dto.DemandeResponseDto;
import ma.srmbk.parc_auto.dto.ListDemandesDto;
import ma.srmbk.parc_auto.dto.MissionDto;
import ma.srmbk.parc_auto.dto.ResolutionProblemeDto;
import ma.srmbk.parc_auto.dto.SuiviProblemeDto;
import ma.srmbk.parc_auto.entity.SuiviProbleme;
import ma.srmbk.parc_auto.entity.Notification;
import ma.srmbk.parc_auto.repository.NotificationRepository;
import ma.srmbk.parc_auto.repository.SuiviProblemeRepository;
import ma.srmbk.parc_auto.dto.SaisieEtatDto;
import ma.srmbk.parc_auto.dto.TableauGestionnaireDto;
import ma.srmbk.parc_auto.dto.VehiculeFicheDto;
import ma.srmbk.parc_auto.entity.Attribution;
import ma.srmbk.parc_auto.entity.Demande;
import ma.srmbk.parc_auto.entity.Dommage;
import ma.srmbk.parc_auto.entity.EtatVehicule;
import ma.srmbk.parc_auto.entity.Localite;
import ma.srmbk.parc_auto.entity.PhotoEtat;
import ma.srmbk.parc_auto.entity.Utilisateur;
import ma.srmbk.parc_auto.entity.Vehicule;
import ma.srmbk.parc_auto.entity.enums.Role;
import ma.srmbk.parc_auto.entity.enums.StatutDemande;
import ma.srmbk.parc_auto.entity.enums.StatutVehicule;
import ma.srmbk.parc_auto.entity.enums.StatutVerification;
import ma.srmbk.parc_auto.entity.enums.TypeEtat;
import ma.srmbk.parc_auto.repository.AttributionRepository;
import ma.srmbk.parc_auto.repository.DemandeRepository;
import ma.srmbk.parc_auto.repository.DommageRepository;
import ma.srmbk.parc_auto.repository.EtatVehiculeRepository;
import ma.srmbk.parc_auto.repository.LocaliteRepository;
import ma.srmbk.parc_auto.repository.PhotoEtatRepository;
import ma.srmbk.parc_auto.repository.UtilisateurRepository;
import ma.srmbk.parc_auto.repository.VehiculeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Missions : ce qui se passe après l'attribution du véhicule.
 * ACCEPTEE --(état de départ, agent)--> EN_COURS
 * EN_COURS --(état de retour, agent)--> CLOTUREE (véhicule rendu au parc)
 * Le gestionnaire peut ensuite vérifier le retour (conforme / anomalie, maintenance).
 * RETOUR_SAISI n'existe plus que pour les retours saisis avant ce changement.
 */
@Service
@Transactional
public class MissionService {

    private static final Set<StatutDemande> STATUTS_MISSION = Set.of(
            StatutDemande.ACCEPTEE,
            StatutDemande.EN_COURS,
            StatutDemande.RETOUR_SAISI,
            StatutDemande.CLOTUREE
    );

    private static final Set<StatutDemande> STATUTS_MISSION_ACTIVE = Set.of(
            StatutDemande.ACCEPTEE,
            StatutDemande.EN_COURS,
            StatutDemande.RETOUR_SAISI
    );

    private static final Set<Integer> PERIODES = Set.of(30, 90, 180, 365);

    private final DemandeRepository demandeRepository;
    private final AttributionRepository attributionRepository;
    private final EtatVehiculeRepository etatRepository;
    private final DommageRepository dommageRepository;
    private final PhotoEtatRepository photoRepository;
    private final VehiculeRepository vehiculeRepository;
    private final LocaliteRepository localiteRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final PhotoStockageService stockage;
    private final DemandeService demandeService;
    private final NotificationService notificationService;
    private final NotificationRepository notificationRepository;
    private final SuiviProblemeRepository suiviRepository;
    private final EntityManager entityManager;

    public MissionService(
            DemandeRepository demandeRepository,
            AttributionRepository attributionRepository,
            EtatVehiculeRepository etatRepository,
            DommageRepository dommageRepository,
            PhotoEtatRepository photoRepository,
            VehiculeRepository vehiculeRepository,
            LocaliteRepository localiteRepository,
            UtilisateurRepository utilisateurRepository,
            PhotoStockageService stockage,
            DemandeService demandeService,
            NotificationService notificationService,
            NotificationRepository notificationRepository,
            SuiviProblemeRepository suiviRepository,
            EntityManager entityManager
    ) {
        this.demandeRepository = demandeRepository;
        this.attributionRepository = attributionRepository;
        this.etatRepository = etatRepository;
        this.dommageRepository = dommageRepository;
        this.photoRepository = photoRepository;
        this.vehiculeRepository = vehiculeRepository;
        this.localiteRepository = localiteRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.stockage = stockage;
        this.demandeService = demandeService;
        this.notificationService = notificationService;
        this.notificationRepository = notificationRepository;
        this.suiviRepository = suiviRepository;
        this.entityManager = entityManager;
    }

    // =========================================================
    // AGENT : MES MISSIONS
    // =========================================================

    @Transactional(readOnly = true)
    public List<MissionDto> mesMissions() {
        Utilisateur agent = getUtilisateurConnecte();
        return toMissions(demandeRepository
                .findByAgentIdAndStatutInOrderByDateDepartDesc(agent.getId(), STATUTS_MISSION));
    }

    @Transactional(readOnly = true)
    public MissionDto findOne(String demandeId) {
        Utilisateur utilisateur = getUtilisateurConnecte();
        Demande demande = getMission(demandeId);
        verifierAccesLecture(utilisateur, demande);
        return toMission(demande);
    }

    public MissionDto saisirDepart(String demandeId, SaisieEtatDto dto, List<MultipartFile> photos) {

        Utilisateur agent = getUtilisateurConnecte();
        Demande demande = getMission(demandeId);
        verifierAgent(agent, demande);

        if (demande.getStatut() != StatutDemande.ACCEPTEE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "L'état de départ ne peut être saisi que pour une mission acceptée.");
        }

        Attribution attribution = demande.getAttribution();

        if (etatRepository.existsByAttributionIdAndType(attribution.getId(), TypeEtat.DEPART)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "L'état de départ est déjà saisi.");
        }

        Vehicule vehicule = attribution.getVehicule();

        if (vehicule.getStatut() == StatutVehicule.EN_MAINTENANCE
                || vehicule.getStatut() == StatutVehicule.INDISPONIBLE
                || vehicule.getStatut() == StatutVehicule.EN_ARRET) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ce véhicule n'est pas disponible pour le moment. Contactez le gestionnaire du parc.");
        }

        String autreMission = missionEnCoursDuVehicule(vehicule.getId(), demande.getId());
        if (autreMission != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ce véhicule n'est pas encore rentré de la mission " + autreMission + ".");
        }

        Integer dernierReleve = dernierKilometrageReleve(vehicule.getId());
        if (dernierReleve != null && dto.kilometrage() < dernierReleve) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Le kilométrage ne peut pas être inférieur au dernier relevé ("
                            + dernierReleve + " km).");
        }

        List<SaisieEtatDto.DommageSaisi> problemes = verifierDommages(dto.dommages());
        stockage.verifier(photos);

        EtatVehicule etat = enregistrerEtat(attribution, TypeEtat.DEPART, dto, agent);
        enregistrerDommages(etat, problemes, agent, false);
        enregistrerPhotos(etat, photos);

        // Problème constaté dès la récupération : le parc est prévenu tout de suite
        if (!problemes.isEmpty()) {
            notifierProblemeSignale(demande, vehicule, agent, problemes);
        }

        vehicule.setKilometrage(dto.kilometrage());
        vehicule.setStatut(StatutVehicule.EN_MISSION);
        vehiculeRepository.save(vehicule);

        demande.setStatut(StatutDemande.EN_COURS);
        demandeRepository.save(demande);

        return recharger(demande.getId());
    }

    public MissionDto saisirRetour(String demandeId, SaisieEtatDto dto, List<MultipartFile> photos) {

        Utilisateur agent = getUtilisateurConnecte();
        Demande demande = getMission(demandeId);
        verifierAgent(agent, demande);

        if (demande.getStatut() != StatutDemande.EN_COURS) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "L'état de retour ne peut être saisi que pour une mission en cours.");
        }

        Attribution attribution = demande.getAttribution();

        EtatVehicule depart = etatRepository
                .findFirstByAttributionIdAndType(attribution.getId(), TypeEtat.DEPART)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT,
                        "Saisissez d'abord l'état de départ."));

        if (etatRepository.existsByAttributionIdAndType(attribution.getId(), TypeEtat.RETOUR)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "L'état de retour est déjà saisi.");
        }

        if (dto.kilometrage() < depart.getKilometrage()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Le kilométrage de retour ne peut pas être inférieur à celui du départ ("
                            + depart.getKilometrage() + " km).");
        }

        List<SaisieEtatDto.DommageSaisi> dommages = verifierDommages(dto.dommages());
        stockage.verifier(photos);

        EtatVehicule etat = enregistrerEtat(attribution, TypeEtat.RETOUR, dto, agent);
        enregistrerDommages(etat, dommages, agent, false);
        enregistrerPhotos(etat, photos);

        Vehicule vehicule = attribution.getVehicule();
        vehicule.setKilometrage(dto.kilometrage());
        if (vehicule.getStatut() == StatutVehicule.EN_MISSION
                && missionEnCoursDuVehicule(vehicule.getId(), demande.getId()) == null) {
            vehicule.setStatut(StatutVehicule.EN_CIRCULATION);
        }
        vehiculeRepository.save(vehicule);

        attribution.setDateCloture(LocalDateTime.now());
        attributionRepository.save(attribution);

        // Véhicule rendu : la demande est clôturée
        demande.setStatut(StatutDemande.CLOTUREE);
        demandeRepository.save(demande);

        return recharger(demande.getId());
    }

    /** Photo d'un état : visible par ceux qui peuvent lire la mission. */
    @Transactional(readOnly = true)
    public PhotoContenu photo(String photoId) {

        Utilisateur utilisateur = getUtilisateurConnecte();

        PhotoEtat photo = photoRepository.findById(photoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Photo introuvable."));

        EtatVehicule etat = etatRepository.findById(photo.getEtatVehiculeId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Photo introuvable."));

        Demande demande = etat.getAttribution().getDemande();
        verifierAccesLecture(utilisateur, demande);

        return new PhotoContenu(stockage.lire(photo.getChemin()), stockage.typeMedia(photo.getChemin()));
    }

    public record PhotoContenu(byte[] contenu, org.springframework.http.MediaType type) {
    }

    // =========================================================
    // GESTIONNAIRE : RETOURS À CONTRÔLER, HISTORIQUE
    // =========================================================

    /**
     * Véhicules rendus par les agents.
     * etat : EN_ATTENTE (à vérifier, défaut), VERIFIE ou TOUS (historique complet).
     */
    @Transactional(readOnly = true)
    public List<MissionDto> retoursAControler(String etat, String search) {

        Utilisateur gestionnaire = getGestionnaireConnecte();
        Boolean verifies = switch (etat == null ? "EN_ATTENTE" : etat.toUpperCase(Locale.ROOT)) {
            case "VERIFIE" -> Boolean.TRUE;
            case "TOUS" -> null;
            default -> Boolean.FALSE;
        };

        List<Demande> demandes = retours(localitesGerees(gestionnaire), verifies);

        String terme = search == null ? "" : search.trim().toLowerCase(Locale.ROOT);
        if (!terme.isEmpty()) {
            demandes = demandes.stream().filter(d -> correspond(d, terme)).toList();
        }

        return toMissions(demandes);
    }

    /** Retours rendus par les agents et pas encore vérifiés par le parc. */
    private List<Demande> retoursNonVerifies(Set<String> localites) {
        return retours(localites, Boolean.FALSE);
    }

    /** verifies : FALSE = à vérifier, TRUE = vérifiés, null = tous. */
    private List<Demande> retours(Set<String> localites, Boolean verifies) {

        if (localites.isEmpty()) {
            return List.of();
        }

        List<Demande> demandes = demandeRepository.findByLocaliteIdInAndStatutInOrderByDateDepartDesc(
                localites, Set.of(StatutDemande.RETOUR_SAISI, StatutDemande.CLOTUREE));

        List<String> attributionIds = demandes.stream()
                .map(Demande::getAttribution)
                .filter(Objects::nonNull)
                .map(Attribution::getId)
                .toList();

        if (attributionIds.isEmpty()) {
            return List.of();
        }

        Set<String> aVerifier = etatRepository.findByAttributionIdIn(attributionIds).stream()
                .filter(e -> e.getType() == TypeEtat.RETOUR)
                .filter(e -> verifies == null || verifies == (e.getStatutVerification() != null
                        && e.getStatutVerification() != StatutVerification.EN_ATTENTE))
                .map(EtatVehicule::getAttributionId)
                .collect(Collectors.toSet());

        return demandes.stream()
                .filter(d -> d.getAttribution() != null && aVerifier.contains(d.getAttribution().getId()))
                .toList();
    }

    /**
     * Problèmes signalés par les agents à la récupération d'un véhicule.
     * etat : EN_ATTENTE (défaut), RESOLU ou TOUS (historique complet).
     */
    @Transactional(readOnly = true)
    public List<MissionDto> problemesSignales(String etat, String search) {

        Utilisateur gestionnaire = getGestionnaireConnecte();
        Boolean resolus = switch (etat == null ? "EN_ATTENTE" : etat.toUpperCase(Locale.ROOT)) {
            case "RESOLU" -> Boolean.TRUE;
            case "TOUS" -> null;
            default -> Boolean.FALSE;
        };

        List<Demande> demandes = problemes(localitesGerees(gestionnaire), resolus);

        String terme = search == null ? "" : search.trim().toLowerCase(Locale.ROOT);
        if (!terme.isEmpty()) {
            demandes = demandes.stream().filter(d -> correspond(d, terme)).toList();
        }

        return toMissions(demandes);
    }

    /** Historique d'un problème signalé, du signalement à la résolution. */
    @Transactional(readOnly = true)
    public List<SuiviProblemeDto> suiviProbleme(String demandeId) {

        Utilisateur utilisateur = getUtilisateurConnecte();
        Demande demande = getMission(demandeId);
        verifierAccesLecture(utilisateur, demande);

        EtatVehicule depart = departAvecProbleme(demande);
        if (depart == null) {
            return List.of();
        }

        List<SuiviProblemeDto> etapes = new ArrayList<>();

        // 1. Signalement par l'agent
        List<String> problemes = dommageRepository
                .findByEtatVehiculeIdInOrderByCreatedAtAsc(List.of(depart.getId())).stream()
                .map(d -> ZonesDommage.libelle(d.getZone()) + " : " + d.getDescription())
                .toList();
        etapes.add(new SuiviProblemeDto("SIGNALE", depart.getDateSaisie(), resume(depart.getAuteur()),
                depart.getRemarque(), problemes));

        // 2. Personnes prévenues
        List<Notification> prevenus = notificationRepository
                .findByDemandeIdAndTypeOrderByCreatedAtAsc(demande.getId(), NotificationService.PROBLEME_SIGNALE);
        if (!prevenus.isEmpty()) {
            List<String> noms = utilisateurRepository
                    .findAllById(prevenus.stream().map(Notification::getDestinataireId).distinct().toList())
                    .stream()
                    .map(u -> u.getPrenom() + " " + u.getNom() + " (" + u.getMatricule() + ")")
                    .toList();
            etapes.add(new SuiviProblemeDto("NOTIFIE", prevenus.get(0).getCreatedAt(), null, null, noms));
        }

        // 3. Suivi noté par le gestionnaire
        for (SuiviProbleme suivi : suiviRepository.findByDemandeIdOrderByCreatedAtAsc(demande.getId())) {
            etapes.add(new SuiviProblemeDto(suivi.getType(), suivi.getCreatedAt(), resume(suivi.getAuteur()),
                    suivi.getCommentaire(), List.of()));
        }

        // 4. Résolution
        if (depart.getDateVerification() != null) {
            etapes.add(new SuiviProblemeDto("RESOLU", depart.getDateVerification(), resume(depart.getVerificateur()),
                    depart.getCommentaireVerification(), List.of()));
        }

        etapes.sort(java.util.Comparator.comparing(SuiviProblemeDto::date,
                java.util.Comparator.nullsLast(java.util.Comparator.naturalOrder())));
        return etapes;
    }

    /** Le gestionnaire note une étape (garage contacté, pièce commandée…) ; l'agent est prévenu. */
    public List<SuiviProblemeDto> ajouterSuivi(String demandeId, ResolutionProblemeDto dto) {

        Utilisateur gestionnaire = getGestionnaireConnecte();
        Demande demande = getMission(demandeId);

        if (!localitesGerees(gestionnaire).contains(demande.getLocaliteId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Cette mission ne relève pas de votre localité.");
        }

        EtatVehicule depart = departAvecProbleme(demande);
        if (depart == null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Aucun problème n'a été signalé à la récupération de ce véhicule.");
        }
        if (depart.getDateVerification() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce problème est déjà résolu.");
        }

        SuiviProbleme suivi = new SuiviProbleme();
        suivi.setDemandeId(demande.getId());
        suivi.setAuteurId(gestionnaire.getId());
        suivi.setType("NOTE");
        suivi.setCommentaire(normaliser(dto.commentaire()));
        suiviRepository.saveAndFlush(suivi);

        notificationService.notifier(
                List.of(demande.getAgentId()),
                NotificationService.PROBLEME_SUIVI,
                "Suivi du problème · " + demande.getNumeroSuivi(),
                suivi.getCommentaire(),
                "/demandes",
                demande.getId());

        entityManager.flush();
        entityManager.clear();
        return suiviProbleme(demandeId);
    }

    /** État de départ de la mission s'il porte des problèmes signalés, sinon null. */
    private EtatVehicule departAvecProbleme(Demande demande) {
        Attribution attribution = demande.getAttribution();
        if (attribution == null) {
            return null;
        }
        return etatRepository.findFirstByAttributionIdAndType(attribution.getId(), TypeEtat.DEPART)
                .filter(d -> dommageRepository.existsByEtatVehiculeId(d.getId()))
                .orElse(null);
    }

    public MissionDto resoudreProbleme(String demandeId, ResolutionProblemeDto dto) {

        Utilisateur gestionnaire = getGestionnaireConnecte();
        Demande demande = getMission(demandeId);

        if (!localitesGerees(gestionnaire).contains(demande.getLocaliteId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Cette mission ne relève pas de votre localité.");
        }

        Attribution attribution = demande.getAttribution();
        EtatVehicule depart = attribution == null ? null : etatRepository
                .findFirstByAttributionIdAndType(attribution.getId(), TypeEtat.DEPART)
                .orElse(null);

        if (depart == null || dommageRepository
                .findByEtatVehiculeIdInOrderByCreatedAtAsc(List.of(depart.getId())).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Aucun problème n'a été signalé à la récupération de ce véhicule.");
        }

        if (depart.getDateVerification() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce problème est déjà marqué comme résolu.");
        }

        String commentaire = normaliser(dto.commentaire());

        depart.setStatutVerification(StatutVerification.CONFORME);
        depart.setVerifiePar(gestionnaire.getId());
        depart.setDateVerification(LocalDateTime.now());
        depart.setCommentaireVerification(commentaire);
        etatRepository.save(depart);

        notificationService.notifier(
                List.of(demande.getAgentId()),
                NotificationService.PROBLEME_RESOLU,
                "Problème résolu · " + demande.getNumeroSuivi(),
                "Le parc a traité le problème signalé sur le véhicule "
                        + attribution.getVehicule().getMatricule() + " : " + commentaire,
                "/demandes",
                demande.getId());

        return recharger(demande.getId());
    }

    private List<Demande> problemesNonResolus(Set<String> localites) {
        return problemes(localites, Boolean.FALSE);
    }

    /** resolus : FALSE = en attente, TRUE = résolus, null = tous. */
    private List<Demande> problemes(Set<String> localites, Boolean resolus) {

        if (localites.isEmpty()) {
            return List.of();
        }

        List<Demande> demandes = demandeRepository.findByLocaliteIdInAndStatutInOrderByDateDepartDesc(
                localites, Set.of(StatutDemande.EN_COURS, StatutDemande.RETOUR_SAISI, StatutDemande.CLOTUREE));

        List<String> attributionIds = demandes.stream()
                .map(Demande::getAttribution)
                .filter(Objects::nonNull)
                .map(Attribution::getId)
                .toList();

        if (attributionIds.isEmpty()) {
            return List.of();
        }

        Map<String, EtatVehicule> departs = etatRepository.findByAttributionIdIn(attributionIds).stream()
                .filter(e -> e.getType() == TypeEtat.DEPART)
                .filter(e -> resolus == null || resolus == (e.getDateVerification() != null))
                .collect(Collectors.toMap(EtatVehicule::getId, e -> e));

        if (departs.isEmpty()) {
            return List.of();
        }

        Set<String> avecProbleme = dommageRepository
                .findByEtatVehiculeIdInOrderByCreatedAtAsc(departs.keySet()).stream()
                .map(d -> departs.get(d.getEtatVehiculeId()).getAttributionId())
                .collect(Collectors.toSet());

        return demandes.stream()
                .filter(d -> d.getAttribution() != null && avecProbleme.contains(d.getAttribution().getId()))
                .toList();
    }

    // Gestionnaire de la localité ; à défaut, les administrateurs actifs
    private void notifierProblemeSignale(Demande demande, Vehicule vehicule, Utilisateur agent,
                                         List<SaisieEtatDto.DommageSaisi> problemes) {

        List<String> destinataires = new ArrayList<>();
        Localite localite = demande.getLocaliteId() == null ? null
                : localiteRepository.findById(demande.getLocaliteId()).orElse(null);

        if (localite != null && localite.getGestionnaireId() != null) {
            destinataires.add(localite.getGestionnaireId());
        } else {
            utilisateurRepository.findByRoleAndActifTrueOrderByNomAscPrenomAsc(Role.ADMIN)
                    .forEach(admin -> destinataires.add(admin.getId()));
        }

        String detail = problemes.stream()
                .map(p -> libelleZone(p.zone()) + " : " + p.description().trim())
                .collect(Collectors.joining(" ; "));

        notificationService.notifier(
                destinataires,
                NotificationService.PROBLEME_SIGNALE,
                "Problème signalé · " + vehicule.getMatricule(),
                agent.getPrenom() + " " + agent.getNom() + " (" + demande.getNumeroSuivi() + ") : " + detail,
                "/demandes/a-traiter?onglet=problemes",
                demande.getId());
    }

    private String libelleZone(String zone) {
        return ZonesDommage.libelle(zone);
    }

    @Transactional(readOnly = true)
    public List<MissionDto> historique(String search, StatutDemande statut) {

        Utilisateur gestionnaire = getGestionnaireConnecte();

        Set<StatutDemande> statuts = statut != null && STATUTS_MISSION.contains(statut)
                ? Set.of(statut)
                : STATUTS_MISSION;

        List<Demande> demandes = demandeRepository.findByLocaliteIdInAndStatutInOrderByDateDepartDesc(
                localitesGerees(gestionnaire), statuts);

        String terme = search == null ? "" : search.trim().toLowerCase(Locale.ROOT);

        if (!terme.isEmpty()) {
            demandes = demandes.stream().filter(d -> correspond(d, terme)).toList();
        }

        return toMissions(demandes);
    }

    public MissionDto controler(String demandeId, ControleRetourDto dto) {

        Utilisateur gestionnaire = getGestionnaireConnecte();
        Demande demande = getMission(demandeId);

        if (!localitesGerees(gestionnaire).contains(demande.getLocaliteId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Cette mission ne relève pas de votre localité.");
        }

        if (demande.getStatut() != StatutDemande.RETOUR_SAISI
                && demande.getStatut() != StatutDemande.CLOTUREE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Seul un véhicule rendu peut être vérifié.");
        }

        if (dto.decision() == StatutVerification.EN_ATTENTE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Choisissez la décision : retour conforme ou anomalie.");
        }

        String commentaire = normaliser(dto.commentaire());

        if (dto.decision() == StatutVerification.ANOMALIE && commentaire == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Un commentaire est obligatoire en cas d'anomalie.");
        }

        Attribution attribution = demande.getAttribution();

        EtatVehicule retour = etatRepository
                .findFirstByAttributionIdAndType(attribution.getId(), TypeEtat.RETOUR)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT,
                        "L'état de retour est introuvable."));

        if (retour.getStatutVerification() != null
                && retour.getStatutVerification() != StatutVerification.EN_ATTENTE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce retour a déjà été vérifié.");
        }

        List<SaisieEtatDto.DommageSaisi> ajouts = verifierDommages(dto.dommagesAjoutes());
        LocalDateTime maintenant = LocalDateTime.now();

        retour.setStatutVerification(dto.decision());
        retour.setVerifiePar(gestionnaire.getId());
        retour.setDateVerification(maintenant);
        retour.setCommentaireVerification(commentaire);
        retour.setMiseEnMaintenance(dto.miseEnMaintenance());
        etatRepository.save(retour);

        enregistrerDommages(retour, ajouts, gestionnaire, true);

        if (attribution.getDateCloture() == null) {
            attribution.setDateCloture(maintenant);
            attributionRepository.save(attribution);
        }

        Vehicule vehicule = attribution.getVehicule();
        if (dto.miseEnMaintenance()) {
            vehicule.setStatut(StatutVehicule.EN_MAINTENANCE);
        } else if (demande.getStatut() == StatutDemande.RETOUR_SAISI
                && missionEnCoursDuVehicule(vehicule.getId(), demande.getId()) == null) {
            vehicule.setStatut(StatutVehicule.EN_CIRCULATION);
        }
        vehiculeRepository.save(vehicule);

        demande.setStatut(StatutDemande.CLOTUREE);
        demandeRepository.save(demande);

        return recharger(demande.getId());
    }

    // =========================================================
    // ÉTAT DES VÉHICULES : historique de tous les contrôles
    // =========================================================

    /**
     * Tous les contrôles d'état (départ et retour) des localités gérées,
     * entre du et au inclus (dates facultatives). Les autres filtres
     * (agent, véhicule, type…) et l'analyse se font côté écran.
     */
    @Transactional(readOnly = true)
    public List<ControleEtatDto> controles(java.time.LocalDate du, java.time.LocalDate au) {

        Utilisateur gestionnaire = getGestionnaireConnecte();
        Set<String> localites = localitesGerees(gestionnaire);

        if (localites.isEmpty()) {
            return List.of();
        }

        LocalDateTime debut = du != null ? du.atStartOfDay() : LocalDateTime.of(2000, 1, 1, 0, 0);
        LocalDateTime fin = au != null ? au.plusDays(1).atStartOfDay() : LocalDateTime.of(2100, 1, 1, 0, 0);

        List<EtatVehicule> etats = etatRepository.controles(localites, debut, fin);

        if (etats.isEmpty()) {
            return List.of();
        }

        List<String> etatIds = etats.stream().map(EtatVehicule::getId).toList();

        Map<String, List<Dommage>> dommages = dommageRepository
                .findByEtatVehiculeIdInOrderByCreatedAtAsc(etatIds)
                .stream().collect(Collectors.groupingBy(Dommage::getEtatVehiculeId));

        Map<String, Long> photos = photoRepository
                .findByEtatVehiculeIdInOrderByCreatedAtAsc(etatIds)
                .stream().collect(Collectors.groupingBy(PhotoEtat::getEtatVehiculeId, Collectors.counting()));

        // Kilométrage de départ de chaque mission, pour les km parcourus au retour
        Set<String> attributionsRetour = etats.stream()
                .filter(e -> e.getType() == TypeEtat.RETOUR)
                .map(EtatVehicule::getAttributionId)
                .collect(Collectors.toSet());

        Map<String, Integer> kmDepart = attributionsRetour.isEmpty() ? Map.of()
                : etatRepository.findByAttributionIdIn(attributionsRetour).stream()
                        .filter(e -> e.getType() == TypeEtat.DEPART && e.getKilometrage() != null)
                        .collect(Collectors.toMap(EtatVehicule::getAttributionId,
                                EtatVehicule::getKilometrage, (a, b) -> a));

        return etats.stream().map(etat -> {

            Attribution attribution = etat.getAttribution();
            Demande demande = attribution.getDemande();
            Vehicule vehicule = attribution.getVehicule();
            Localite localite = demande.getLocalite();

            Integer parcourus = null;
            if (etat.getType() == TypeEtat.RETOUR && etat.getKilometrage() != null) {
                Integer depart = kmDepart.get(etat.getAttributionId());
                if (depart != null) {
                    parcourus = Math.max(0, etat.getKilometrage() - depart);
                }
            }

            return new ControleEtatDto(
                    etat.getId(),
                    etat.getType(),
                    etat.getDateSaisie(),
                    etat.getKilometrage(),
                    parcourus,
                    etat.getNiveauCarburant(),
                    etat.getRemarque(),
                    etat.getStatutVerification(),
                    etat.getDateVerification(),
                    etat.getCommentaireVerification(),
                    resume(etat.getVerificateur()),
                    etat.getMiseEnMaintenance(),
                    resume(etat.getAuteur()),
                    new ControleEtatDto.DemandeControleDto(
                            demande.getId(), demande.getNumeroSuivi(), demande.getStatut(),
                            demande.getDestination(), demande.getMotif()),
                    new ControleEtatDto.VehiculeControleDto(
                            vehicule.getId(), vehicule.getMatricule(), vehicule.getMarque(),
                            vehicule.getGenre(), vehicule.getCategorie()),
                    localite != null
                            ? new DemandeResponseDto.LocaliteResumeDto(localite.getId(), localite.getCode(), localite.getNom())
                            : null,
                    dommages.getOrDefault(etat.getId(), List.of()).stream()
                            .map(d -> new MissionDto.DommageDto(
                                    d.getId(), d.getZone(), d.getDescription(),
                                    Boolean.TRUE.equals(d.getAjouteParGestionnaire()),
                                    d.getNote(), d.getCreatedAt()))
                            .toList(),
                    photos.getOrDefault(etat.getId(), 0L).intValue(),
                    demande.getEntite() != null
                            ? new DemandeResponseDto.EntiteResumeDto(demande.getEntite().getId(), demande.getEntite().getNom())
                            : null,
                    resume(attribution.getGestionnaire())
            );
        }).toList();
    }

    // =========================================================
    // FICHE VÉHICULE
    // =========================================================

    @Transactional(readOnly = true)
    public VehiculeFicheDto ficheVehicule(String vehiculeId) {

        Utilisateur gestionnaire = getGestionnaireConnecte();

        Vehicule vehicule = vehiculeRepository.findById(vehiculeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Véhicule introuvable."));

        if (!localitesGerees(gestionnaire).contains(vehicule.getLocaliteId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Ce véhicule ne relève pas de votre localité.");
        }

        List<Demande> demandes = attributionRepository
                .findByVehiculeIdOrderByDateAttributionDesc(vehiculeId)
                .stream()
                .map(Attribution::getDemande)
                .filter(Objects::nonNull)
                .filter(d -> STATUTS_MISSION.contains(d.getStatut()))
                .toList();

        List<MissionDto> missions = toMissions(demandes);

        MissionDto enCours = missions.stream()
                .filter(m -> STATUTS_MISSION_ACTIVE.contains(m.statut()))
                .findFirst()
                .orElse(null);

        // Dernier relevé connu, toutes missions confondues
        VehiculeFicheDto.EtatActuelDto etatActuel = missions.stream()
                .flatMap(m -> java.util.stream.Stream.of(m.depart(), m.retour())
                        .filter(Objects::nonNull)
                        .map(e -> new VehiculeFicheDto.EtatActuelDto(
                                e.kilometrage(), e.niveauCarburant(), e.type(),
                                e.dateSaisie(), m.numeroSuivi())))
                .filter(e -> e.dateSaisie() != null)
                .max(Comparator.comparing(VehiculeFicheDto.EtatActuelDto::dateSaisie))
                .orElse(null);

        List<VehiculeFicheDto.DommageVehiculeDto> dommages = new ArrayList<>();
        for (MissionDto mission : missions) {
            for (MissionDto.EtatDto etat : java.util.Arrays.asList(mission.depart(), mission.retour())) {
                if (etat == null) {
                    continue;
                }
                for (MissionDto.DommageDto d : etat.dommages()) {
                    dommages.add(new VehiculeFicheDto.DommageVehiculeDto(
                            d.id(), d.zone(), d.description(), d.ajouteParGestionnaire(),
                            d.note(), d.createdAt(), mission.id(), mission.numeroSuivi()));
                }
            }
        }
        dommages.sort(Comparator.comparing(
                VehiculeFicheDto.DommageVehiculeDto::createdAt,
                Comparator.nullsLast(Comparator.reverseOrder())));

        return new VehiculeFicheDto(vehiculeId, etatActuel, enCours, dommages, missions);
    }

    /** Dommage réparé ou saisi par erreur : suppression définitive, gestionnaire seulement. */
    public void supprimerDommage(String dommageId) {

        Utilisateur gestionnaire = getGestionnaireConnecte();

        Dommage dommage = dommageRepository.findById(dommageId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Dommage introuvable."));

        EtatVehicule etat = etatRepository.findById(dommage.getEtatVehiculeId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Dommage introuvable."));

        Vehicule vehicule = etat.getAttribution().getVehicule();

        if (!localitesGerees(gestionnaire).contains(vehicule.getLocaliteId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Ce véhicule ne relève pas de votre localité.");
        }

        dommageRepository.delete(dommage);
    }

    // =========================================================
    // TABLEAU DE BORD DU GESTIONNAIRE
    // =========================================================

    @Transactional(readOnly = true)
    public TableauGestionnaireDto tableauGestionnaire(Integer periodeJours) {

        Utilisateur gestionnaire = getGestionnaireConnecte();
        int periode = periodeJours != null && PERIODES.contains(periodeJours) ? periodeJours : 30;
        Set<String> localites = localitesGerees(gestionnaire);

        ListDemandesDto filtre = new ListDemandesDto();
        filtre.setLimit(1);
        long aTraiter = demandeService.aTraiter(filtre).total();

        long disponibles = localites.isEmpty() ? 0
                : vehiculeRepository.countByLocaliteIdInAndStatut(localites, StatutVehicule.EN_CIRCULATION);
        long enMission = localites.isEmpty() ? 0
                : vehiculeRepository.countByLocaliteIdInAndStatut(localites, StatutVehicule.EN_MISSION);
        long retours = retoursNonVerifies(localites).size();
        long problemes = problemesNonResolus(localites).size();

        LocalDateTime depuis = LocalDateTime.now().minusDays(periode);
        List<Demande> demandes = localites.isEmpty() ? List.of()
                : demandeRepository.findByLocaliteIdInAndCreatedAtGreaterThanEqual(localites, depuis);

        List<Demande> missions = demandes.stream()
                .filter(d -> STATUTS_MISSION.contains(d.getStatut()))
                .toList();

        long refusees = demandes.stream().filter(d -> d.getStatut() == StatutDemande.REFUSEE).count();

        // Kilomètres : retour - départ des missions rentrées
        List<String> attributionIds = missions.stream()
                .map(Demande::getAttribution)
                .filter(Objects::nonNull)
                .map(Attribution::getId)
                .toList();

        long kilometres = 0;
        if (!attributionIds.isEmpty()) {
            Map<String, List<EtatVehicule>> parAttribution = etatRepository.findByAttributionIdIn(attributionIds)
                    .stream().collect(Collectors.groupingBy(EtatVehicule::getAttributionId));
            for (List<EtatVehicule> etats : parAttribution.values()) {
                Integer kmDepart = kilometrage(etats, TypeEtat.DEPART);
                Integer kmRetour = kilometrage(etats, TypeEtat.RETOUR);
                if (kmDepart != null && kmRetour != null && kmRetour >= kmDepart) {
                    kilometres += kmRetour - kmDepart;
                }
            }
        }

        Double dureeMoyenne = missions.isEmpty() ? null : missions.stream()
                .mapToDouble(d -> Duration.between(d.getDateDepart(), d.getDateRetourPrevue()).toMinutes() / 60.0)
                .average().orElse(0);

        Double passagers = missions.isEmpty() ? null : missions.stream()
                .mapToInt(d -> d.getNombrePassagers() != null ? d.getNombrePassagers() : 1)
                .average().orElse(0);

        return new TableauGestionnaireDto(
                aTraiter, disponibles, enMission, retours, problemes, periode,
                missions.size(), kilometres, demandes.size(), refusees,
                arrondi(dureeMoyenne), arrondi(passagers));
    }

    // =========================================================
    // ENREGISTREMENT
    // =========================================================

    private EtatVehicule enregistrerEtat(
            Attribution attribution, TypeEtat type, SaisieEtatDto dto, Utilisateur auteur) {

        EtatVehicule etat = new EtatVehicule();
        etat.setAttributionId(attribution.getId());
        etat.setType(type);
        etat.setKilometrage(dto.kilometrage());
        etat.setNiveauCarburant(dto.niveauCarburant());
        etat.setRemarque(normaliser(dto.remarque()));
        etat.setStatutVerification(StatutVerification.EN_ATTENTE);
        etat.setSaisiPar(auteur.getId());
        return etatRepository.saveAndFlush(etat);
    }

    private void enregistrerDommages(
            EtatVehicule etat, List<SaisieEtatDto.DommageSaisi> dommages,
            Utilisateur auteur, boolean parGestionnaire) {

        for (SaisieEtatDto.DommageSaisi saisi : dommages) {
            Dommage dommage = new Dommage();
            dommage.setEtatVehiculeId(etat.getId());
            dommage.setZone(saisi.zone());
            dommage.setDescription(saisi.description().trim());
            dommage.setAjouteParId(auteur.getId());
            dommage.setAjouteParGestionnaire(parGestionnaire);
            dommageRepository.save(dommage);
        }
    }

    // Les fichiers déjà écrits sont supprimés si la suite échoue
    private void enregistrerPhotos(EtatVehicule etat, List<MultipartFile> photos) {

        if (photos == null || photos.isEmpty()) {
            return;
        }

        List<String> ecrits = new ArrayList<>();

        try {
            for (MultipartFile fichier : photos) {
                String chemin = stockage.enregistrer(etat.getId(), fichier);
                ecrits.add(chemin);

                PhotoEtat photo = new PhotoEtat();
                photo.setEtatVehiculeId(etat.getId());
                photo.setChemin(chemin);
                photoRepository.save(photo);
            }
        } catch (RuntimeException e) {
            ecrits.forEach(stockage::supprimer);
            throw e;
        }
    }

    private List<SaisieEtatDto.DommageSaisi> verifierDommages(List<SaisieEtatDto.DommageSaisi> dommages) {

        if (dommages == null) {
            return List.of();
        }

        Set<String> zones = new HashSet<>();

        for (SaisieEtatDto.DommageSaisi dommage : dommages) {
            if (!ZonesDommage.estValide(dommage.zone())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Zone de dommage inconnue.");
            }
            if (!zones.add(dommage.zone())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Une même zone ne peut être déclarée qu'une fois.");
            }
        }

        return dommages;
    }

    // =========================================================
    // RÈGLES ET DROITS
    // =========================================================

    private Demande getMission(String demandeId) {

        Demande demande = demandeRepository.findById(demandeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Mission introuvable."));

        if (!STATUTS_MISSION.contains(demande.getStatut()) || demande.getAttribution() == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Mission introuvable.");
        }

        return demande;
    }

    private void verifierAgent(Utilisateur utilisateur, Demande demande) {
        if (!demande.getAgentId().equals(utilisateur.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Seul l'agent de la mission peut saisir l'état du véhicule.");
        }
    }

    private void verifierAccesLecture(Utilisateur utilisateur, Demande demande) {

        if (demande.getAgentId().equals(utilisateur.getId())) {
            return;
        }

        boolean gestionnaire = (utilisateur.getRole() == Role.GESTIONNAIRE || utilisateur.getRole() == Role.ADMIN)
                && localitesGerees(utilisateur).contains(demande.getLocaliteId());

        if (!gestionnaire) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Mission introuvable.");
        }
    }

    // Admin : toutes les localités ; gestionnaire : celles qu'il gère
    private Set<String> localitesGerees(Utilisateur utilisateur) {

        List<Localite> localites = utilisateur.getRole() == Role.ADMIN
                ? localiteRepository.findAll()
                : localiteRepository.findByGestionnaireIdOrderByNomAsc(utilisateur.getId());

        return localites.stream().map(Localite::getId).collect(Collectors.toSet());
    }

    // Numéro d'une autre mission « en cours » avec ce véhicule, sinon null
    private String missionEnCoursDuVehicule(String vehiculeId, String demandeIdExclue) {
        return attributionRepository.findByVehiculeIdOrderByDateAttributionDesc(vehiculeId)
                .stream()
                .map(Attribution::getDemande)
                .filter(Objects::nonNull)
                .filter(d -> !d.getId().equals(demandeIdExclue))
                .filter(d -> d.getStatut() == StatutDemande.EN_COURS)
                .map(Demande::getNumeroSuivi)
                .findFirst()
                .orElse(null);
    }

    // Plus grand kilométrage relevé dans l'application pour ce véhicule
    private Integer dernierKilometrageReleve(String vehiculeId) {

        List<String> attributionIds = attributionRepository
                .findByVehiculeIdOrderByDateAttributionDesc(vehiculeId)
                .stream().map(Attribution::getId).toList();

        if (attributionIds.isEmpty()) {
            return null;
        }

        return etatRepository.findByAttributionIdIn(attributionIds).stream()
                .map(EtatVehicule::getKilometrage)
                .filter(Objects::nonNull)
                .max(Integer::compareTo)
                .orElse(null);
    }

    private Utilisateur getGestionnaireConnecte() {
        Utilisateur utilisateur = getUtilisateurConnecte();
        if (utilisateur.getRole() != Role.GESTIONNAIRE && utilisateur.getRole() != Role.ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Action réservée au gestionnaire du parc.");
        }
        return utilisateur;
    }

    private Utilisateur getUtilisateurConnecte() {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()
                || authentication.getName() == null
                || authentication.getName().equals("anonymousUser")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentification obligatoire.");
        }

        Utilisateur utilisateur = utilisateurRepository.findByMatricule(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Utilisateur connecté introuvable."));

        if (!Boolean.TRUE.equals(utilisateur.getActif())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Votre compte est désactivé.");
        }

        return utilisateur;
    }

    // =========================================================
    // CONVERSION
    // =========================================================

    // Relit la mission en base pour renvoyer les relations et dates à jour
    private MissionDto recharger(String demandeId) {
        entityManager.flush();
        entityManager.clear();
        return toMission(getMission(demandeId));
    }

    private MissionDto toMission(Demande demande) {
        return toMissions(List.of(demande)).get(0);
    }

    // Charge états, dommages et photos en trois requêtes pour toute la liste
    private List<MissionDto> toMissions(List<Demande> demandes) {

        List<String> attributionIds = demandes.stream()
                .map(Demande::getAttribution)
                .filter(Objects::nonNull)
                .map(Attribution::getId)
                .toList();

        List<EtatVehicule> etats = attributionIds.isEmpty()
                ? List.of()
                : etatRepository.findByAttributionIdIn(attributionIds);

        Collection<String> etatIds = etats.stream().map(EtatVehicule::getId).toList();

        Map<String, List<Dommage>> dommages = etatIds.isEmpty() ? Map.of()
                : dommageRepository.findByEtatVehiculeIdInOrderByCreatedAtAsc(etatIds)
                        .stream().collect(Collectors.groupingBy(Dommage::getEtatVehiculeId));

        Map<String, List<PhotoEtat>> photos = etatIds.isEmpty() ? Map.of()
                : photoRepository.findByEtatVehiculeIdInOrderByCreatedAtAsc(etatIds)
                        .stream().collect(Collectors.groupingBy(PhotoEtat::getEtatVehiculeId));

        Map<String, List<EtatVehicule>> etatsParAttribution = etats.stream()
                .collect(Collectors.groupingBy(EtatVehicule::getAttributionId));

        return demandes.stream().map(demande -> {

            Attribution attribution = demande.getAttribution();
            Vehicule vehicule = attribution != null ? attribution.getVehicule() : null;
            List<EtatVehicule> siens = attribution != null
                    ? etatsParAttribution.getOrDefault(attribution.getId(), List.of())
                    : List.of();

            Localite localite = demande.getLocalite();

            return new MissionDto(
                    demande.getId(),
                    demande.getNumeroSuivi(),
                    demande.getStatut(),
                    demande.getMotif(),
                    demande.getDestination(),
                    demande.getDateDepart(),
                    demande.getDateRetourPrevue(),
                    demande.getNombrePassagers(),
                    resume(demande.getAgent()),
                    localite != null
                            ? new DemandeResponseDto.LocaliteResumeDto(localite.getId(), localite.getCode(), localite.getNom())
                            : null,
                    vehicule != null
                            ? new MissionDto.VehiculeMissionDto(
                                    vehicule.getId(), vehicule.getMatricule(), vehicule.getMarque(),
                                    vehicule.getGenre(), vehicule.getNombrePlaces(), vehicule.getKilometrage())
                            : null,
                    toEtat(trouver(siens, TypeEtat.DEPART), dommages, photos),
                    toEtat(trouver(siens, TypeEtat.RETOUR), dommages, photos)
            );
        }).toList();
    }

    private MissionDto.EtatDto toEtat(
            EtatVehicule etat,
            Map<String, List<Dommage>> dommages,
            Map<String, List<PhotoEtat>> photos) {

        if (etat == null) {
            return null;
        }

        return new MissionDto.EtatDto(
                etat.getId(),
                etat.getType(),
                etat.getKilometrage(),
                etat.getNiveauCarburant(),
                etat.getRemarque(),
                etat.getStatutVerification(),
                etat.getDateSaisie(),
                resume(etat.getAuteur()),
                etat.getDateVerification(),
                etat.getCommentaireVerification(),
                resume(etat.getVerificateur()),
                etat.getMiseEnMaintenance(),
                dommages.getOrDefault(etat.getId(), List.of()).stream()
                        .map(d -> new MissionDto.DommageDto(
                                d.getId(), d.getZone(), d.getDescription(),
                                Boolean.TRUE.equals(d.getAjouteParGestionnaire()),
                                d.getNote(), d.getCreatedAt()))
                        .toList(),
                photos.getOrDefault(etat.getId(), List.of()).stream()
                        .map(p -> new MissionDto.PhotoDto(p.getId(), p.getCreatedAt()))
                        .toList()
        );
    }

    private EtatVehicule trouver(List<EtatVehicule> etats, TypeEtat type) {
        return etats.stream().filter(e -> e.getType() == type).findFirst().orElse(null);
    }

    private Integer kilometrage(List<EtatVehicule> etats, TypeEtat type) {
        EtatVehicule etat = trouver(etats, type);
        return etat != null ? etat.getKilometrage() : null;
    }

    private DemandeResponseDto.UtilisateurResumeDto resume(Utilisateur utilisateur) {
        if (utilisateur == null) {
            return null;
        }
        return new DemandeResponseDto.UtilisateurResumeDto(
                utilisateur.getId(), utilisateur.getMatricule(), utilisateur.getNom(), utilisateur.getPrenom());
    }

    private boolean correspond(Demande demande, String terme) {

        Attribution attribution = demande.getAttribution();
        Vehicule vehicule = attribution != null ? attribution.getVehicule() : null;
        Utilisateur agent = demande.getAgent();

        String texte = String.join(" ",
                Objects.toString(demande.getNumeroSuivi(), ""),
                Objects.toString(demande.getDestination(), ""),
                Objects.toString(demande.getMotif(), ""),
                vehicule != null ? Objects.toString(vehicule.getMatricule(), "") : "",
                vehicule != null ? Objects.toString(vehicule.getMarque(), "") : "",
                agent != null ? agent.getNom() + " " + agent.getPrenom() + " " + agent.getMatricule() : ""
        ).toLowerCase(Locale.ROOT);

        return texte.contains(terme);
    }

    private String normaliser(String valeur) {
        if (valeur == null) {
            return null;
        }
        String propre = valeur.trim();
        return propre.isEmpty() ? null : propre;
    }

    private Double arrondi(Double valeur) {
        return valeur == null ? null : Math.round(valeur * 10) / 10.0;
    }
}
