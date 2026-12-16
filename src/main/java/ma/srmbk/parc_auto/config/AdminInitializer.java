
package ma.srmbk.parc_auto.config;

import ma.srmbk.parc_auto.entity.Utilisateur;
import ma.srmbk.parc_auto.entity.enums.Role;
import ma.srmbk.parc_auto.repository.UtilisateurRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminInitializer {

    @Bean
    CommandLineRunner initAdmin(
            UtilisateurRepository utilisateurRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {

            if (utilisateurRepository.existsByMatricule("ADMIN001")) {
                return;
            }

            Utilisateur admin = new Utilisateur();

            admin.setMatricule("ADMIN001");
            admin.setNom("ADMIN");
            admin.setPrenom("SYSTEME");
            admin.setEmail("admin@srmbk.ma");
            admin.setPasswordHash(
                    passwordEncoder.encode("Admin@123")
            );
            admin.setRole(Role.ADMIN);
            admin.setActif(true);
            admin.setMustChangePassword(true);
            admin.setFailedLoginCount(0);
            admin.setAbsent(false);

            utilisateurRepository.save(admin);

            System.out.println("=================================");
            System.out.println("Compte ADMIN de test créé !");
            System.out.println("Matricule : ADMIN001");
            System.out.println("Mot de passe : Admin@123");
            System.out.println("=================================");
        };
    }
}
