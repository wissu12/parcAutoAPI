package ma.srmbk.parc_auto.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.UUID;

/**
 * Stockage des photos d'état sur disque, dans le dossier « parc-auto.uploads.dir ».
 * Seules les images JPEG, PNG et WebP sont acceptées (contrôle sur le contenu réel).
 */
@Service
public class PhotoStockageService {

    public static final int MAX_PHOTOS = 8;
    private static final long TAILLE_MAX = 8L * 1024 * 1024;

    private final Path racine;

    public PhotoStockageService(@Value("${parc-auto.uploads.dir:uploads}") String dossier) {
        this.racine = Paths.get(dossier).toAbsolutePath().normalize();
    }

    /** Vérifie les fichiers avant tout enregistrement en base. */
    public void verifier(java.util.List<MultipartFile> photos) {

        if (photos == null) {
            return;
        }

        if (photos.size() > MAX_PHOTOS) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, MAX_PHOTOS + " photos au maximum.");
        }

        for (MultipartFile photo : photos) {
            if (photo.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Une photo est vide.");
            }
            if (photo.getSize() > TAILLE_MAX) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Une photo dépasse 8 Mo.");
            }
            if (extension(photo) == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Seules les images JPEG, PNG ou WebP sont acceptées.");
            }
        }
    }

    /** Enregistre la photo et renvoie son chemin relatif (stocké en base). */
    public String enregistrer(String etatId, MultipartFile photo) {

        String extension = extension(photo);

        if (extension == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Seules les images JPEG, PNG ou WebP sont acceptées.");
        }

        String relatif = "etats/" + etatId + "/" + UUID.randomUUID() + "." + extension;
        Path cible = resoudre(relatif);

        try {
            Files.createDirectories(cible.getParent());
            try (InputStream in = photo.getInputStream()) {
                Files.copy(in, cible);
            }
        } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR, "Impossible d'enregistrer la photo.");
        }

        return relatif;
    }

    public byte[] lire(String relatif) {
        try {
            return Files.readAllBytes(resoudre(relatif));
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Photo introuvable.");
        }
    }

    public void supprimer(String relatif) {
        try {
            Files.deleteIfExists(resoudre(relatif));
        } catch (IOException ignored) {
            // Fichier orphelin sans conséquence
        }
    }

    public MediaType typeMedia(String relatif) {
        if (relatif.endsWith(".png")) {
            return MediaType.IMAGE_PNG;
        }
        if (relatif.endsWith(".webp")) {
            return MediaType.parseMediaType("image/webp");
        }
        return MediaType.IMAGE_JPEG;
    }

    // Empêche toute sortie du dossier de stockage
    private Path resoudre(String relatif) {
        Path chemin = racine.resolve(relatif).normalize();
        if (!chemin.startsWith(racine)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Chemin invalide.");
        }
        return chemin;
    }

    // Type déduit des premiers octets, pas du nom ni de l'en-tête envoyé
    private String extension(MultipartFile photo) {

        byte[] entete = new byte[12];

        try (InputStream in = photo.getInputStream()) {
            int lus = in.readNBytes(entete, 0, entete.length);
            if (lus < 4) {
                return null;
            }
        } catch (IOException e) {
            return null;
        }

        if ((entete[0] & 0xFF) == 0xFF && (entete[1] & 0xFF) == 0xD8 && (entete[2] & 0xFF) == 0xFF) {
            return "jpg";
        }
        if ((entete[0] & 0xFF) == 0x89 && entete[1] == 'P' && entete[2] == 'N' && entete[3] == 'G') {
            return "png";
        }
        if (Arrays.equals(Arrays.copyOfRange(entete, 0, 4), "RIFF".getBytes())
                && Arrays.equals(Arrays.copyOfRange(entete, 8, 12), "WEBP".getBytes())) {
            return "webp";
        }
        return null;
    }
}
