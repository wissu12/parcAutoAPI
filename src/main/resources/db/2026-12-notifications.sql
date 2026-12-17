-- Notifications (cloche du bandeau) : problème signalé à la récupération, problème résolu…
CREATE TABLE IF NOT EXISTS notifications (
  id             CHAR(36)     NOT NULL,
  destinataire_id CHAR(36)    NOT NULL,
  type           VARCHAR(40)  NOT NULL,
  titre          VARCHAR(160) NOT NULL,
  message        VARCHAR(500) NULL,
  lien           VARCHAR(255) NULL,
  demande_id     CHAR(36)     NULL,
  lue            BIT(1)       NOT NULL DEFAULT b'0',
  created_at     DATETIME(6)  NOT NULL,
  PRIMARY KEY (id),
  KEY idx_notifications_destinataire (destinataire_id, lue, created_at),
  CONSTRAINT fk_notifications_destinataire FOREIGN KEY (destinataire_id) REFERENCES utilisateurs (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
