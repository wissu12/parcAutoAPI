-- Historique des retours vérifiés : garder la décision « mise en maintenance » du gestionnaire
ALTER TABLE etats_vehicule
  ADD COLUMN mise_en_maintenance BIT(1) NULL AFTER commentaire_verification;
