-- Un schéma MySQL (= base de données) par contexte métier.
-- Idempotent : peut être rejoué à chaque démarrage.
CREATE DATABASE IF NOT EXISTS geo     CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE DATABASE IF NOT EXISTS catalog CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE DATABASE IF NOT EXISTS crm     CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE DATABASE IF NOT EXISTS retail  CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
