-- Suivi des problèmes signalés à la récupération d'un véhicule :
-- chaque étape notée par le gestionnaire (garage contacté, pièce commandée, véhicule échangé…)
CREATE TABLE IF NOT EXISTS suivis_probleme (
  id          CHAR(36)     NOT NULL,
  demande_id  CHAR(36)     NOT NULL,
  auteur_id   CHAR(36)     NOT NULL,
  type        VARCHAR(20)  NOT NULL,
  commentaire VARCHAR(500) NOT NULL,
  created_at  DATETIME(6)  NOT NULL,
  PRIMARY KEY (id),
  KEY idx_suivis_probleme_demande (demande_id, created_at),
  CONSTRAINT fk_suivis_probleme_demande FOREIGN KEY (demande_id) REFERENCES demandes (id),
  CONSTRAINT fk_suivis_probleme_auteur FOREIGN KEY (auteur_id) REFERENCES utilisateurs (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
