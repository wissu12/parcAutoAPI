-- ParcAuto : contrôle des retours de mission
-- À exécuter une fois sur la base parc_auto_bk (ddl-auto=none).
-- Ajoute le commentaire saisi par le gestionnaire lors du contrôle du retour.

ALTER TABLE etats_vehicule
    ADD COLUMN commentaire_verification VARCHAR(500) NULL AFTER date_verification;
