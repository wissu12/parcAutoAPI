
package ma.srmbk.parc_auto.security;

import java.time.LocalDateTime;

import ma.srmbk.parc_auto.entity.Utilisateur;
import ma.srmbk.parc_auto.repository.UtilisateurRepository;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UtilisateurRepository utilisateurRepository;

    public CustomUserDetailsService(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String matricule)
            throws UsernameNotFoundException {

        Utilisateur utilisateur = utilisateurRepository.findByMatricule(matricule)
                .orElseThrow(() ->
                        new UsernameNotFoundException("Utilisateur introuvable."));

        boolean compteBloque =
                utilisateur.getLockedUntil() != null
                        && utilisateur.getLockedUntil().isAfter(LocalDateTime.now());

        return User.builder()
                .username(utilisateur.getMatricule())
                .password(utilisateur.getPasswordHash())
                .roles(utilisateur.getRole().name())
                .disabled(!Boolean.TRUE.equals(utilisateur.getActif()))
                .accountLocked(compteBloque)
                .build();
    }
}
