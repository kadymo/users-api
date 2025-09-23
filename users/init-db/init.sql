USE sd3db;

CREATE TABLE IF NOT EXISTS users (
    `id` VARCHAR(36) NOT NULL,
    `name` VARCHAR(200) NOT NULL,
    `login` VARCHAR(255) NOT NULL,
    `password` VARCHAR(100) NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE INDEX `id_UNIQUE` (`id` ASC) VISIBLE
    );

INSERT INTO users (id, name, login, password)
VALUES
    (UUID(), 'jvictor', 'jvictor@email.com', 'victor123'),
    (UUID(), 'maria_dev', 'maria.dev@email.com', 'maria345'),
    (UUID(), 'carlos99', 'carlos99@email.com', 'carlos567'),
    (UUID(), 'ana_silva', 'ana.silva@email.com', 'silva789'),
    (UUID(), 'pedro_alves', 'pedro.alve@email.com', 'pedro101'),
    (UUID(), 'lucia_mendes', 'lucia.mendes@email.com', 'lucia202'),
    (UUID(), 'rafael_costa', 'rafael.costa@email.com', 'rafael303'),
    (UUID(), 'sofia_oliveira', 'sofia.oliveira@email.com', 'sofia404'),
    (UUID(), 'bruno_santos', 'bruno.santos@email.com', 'bruno505'),
    (UUID(), 'clara_pereira', 'clara.pereira@email.com', 'clara606');