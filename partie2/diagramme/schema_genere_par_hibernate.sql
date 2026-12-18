CREATE TABLE `geo`.`address` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `district` varchar(60) DEFAULT NULL,
  `latitude` decimal(9,6) DEFAULT NULL,
  `line1` varchar(120) NOT NULL,
  `line2` varchar(120) DEFAULT NULL,
  `longitude` decimal(9,6) DEFAULT NULL,
  `postal_code` varchar(12) DEFAULT NULL,
  `city_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_address_city` (`city_id`),
  CONSTRAINT `fk_address_city` FOREIGN KEY (`city_id`) REFERENCES `city` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
;

CREATE TABLE `geo`.`city` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `name` varchar(80) NOT NULL,
  `country_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_city_name_country` (`name`,`country_id`),
  KEY `fk_city_country` (`country_id`),
  CONSTRAINT `fk_city_country` FOREIGN KEY (`country_id`) REFERENCES `country` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
;

CREATE TABLE `geo`.`country` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `iso_code` varchar(2) NOT NULL,
  `name` varchar(80) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_country_iso_code` (`iso_code`),
  UNIQUE KEY `uk_country_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
;

CREATE TABLE `catalog`.`actor` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `first_name` varchar(60) NOT NULL,
  `last_name` varchar(60) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_actor_last_name` (`last_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
;

CREATE TABLE `catalog`.`category` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `name` varchar(40) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_category_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
;

CREATE TABLE `catalog`.`film` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `description` text,
  `length_minutes` int DEFAULT NULL,
  `rating` varchar(10) DEFAULT NULL,
  `release_year` smallint DEFAULT NULL,
  `replacement_cost` decimal(10,2) NOT NULL,
  `title` varchar(255) NOT NULL,
  `language_id` bigint NOT NULL,
  `original_language_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_film_title` (`title`),
  KEY `fk_film_language` (`language_id`),
  KEY `fk_film_original_language` (`original_language_id`),
  CONSTRAINT `fk_film_language` FOREIGN KEY (`language_id`) REFERENCES `language` (`id`),
  CONSTRAINT `fk_film_original_language` FOREIGN KEY (`original_language_id`) REFERENCES `language` (`id`),
  CONSTRAINT `film_chk_1` CHECK ((`rating` in (_utf8mb4'G',_utf8mb4'PG',_utf8mb4'PG_13',_utf8mb4'R',_utf8mb4'NC_17'))),
  CONSTRAINT `film_chk_2` CHECK ((`release_year` >= 1888))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
;

CREATE TABLE `catalog`.`film_actor` (
  `film_id` bigint NOT NULL,
  `actor_id` bigint NOT NULL,
  PRIMARY KEY (`film_id`,`actor_id`),
  KEY `fk_film_actor_actor` (`actor_id`),
  CONSTRAINT `fk_film_actor_actor` FOREIGN KEY (`actor_id`) REFERENCES `actor` (`id`),
  CONSTRAINT `fk_film_actor_film` FOREIGN KEY (`film_id`) REFERENCES `film` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
;

CREATE TABLE `catalog`.`film_category` (
  `film_id` bigint NOT NULL,
  `category_id` bigint NOT NULL,
  PRIMARY KEY (`film_id`,`category_id`),
  KEY `fk_film_category_category` (`category_id`),
  CONSTRAINT `fk_film_category_category` FOREIGN KEY (`category_id`) REFERENCES `category` (`id`),
  CONSTRAINT `fk_film_category_film` FOREIGN KEY (`film_id`) REFERENCES `film` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
;

CREATE TABLE `catalog`.`film_feature` (
  `film_id` bigint NOT NULL,
  `feature` varchar(30) NOT NULL,
  PRIMARY KEY (`film_id`,`feature`),
  CONSTRAINT `fk_film_feature_film` FOREIGN KEY (`film_id`) REFERENCES `film` (`id`),
  CONSTRAINT `film_feature_chk_1` CHECK ((`feature` in (_utf8mb4'TRAILERS',_utf8mb4'COMMENTARIES',_utf8mb4'DELETED_SCENES',_utf8mb4'BEHIND_THE_SCENES')))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
;

CREATE TABLE `catalog`.`language` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `code` varchar(3) NOT NULL,
  `name` varchar(40) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_language_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
;

CREATE TABLE `crm`.`customer` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `active` bit(1) NOT NULL,
  `email` varchar(120) DEFAULT NULL,
  `first_name` varchar(60) NOT NULL,
  `last_name` varchar(60) NOT NULL,
  `phone` varchar(30) DEFAULT NULL,
  `registered_on` date NOT NULL,
  `address_id` bigint DEFAULT NULL,
  `preferred_store_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_customer_email` (`email`),
  KEY `idx_customer_last_name` (`last_name`),
  KEY `fk_customer_address` (`address_id`),
  KEY `fk_customer_preferred_store` (`preferred_store_id`),
  CONSTRAINT `fk_customer_address` FOREIGN KEY (`address_id`) REFERENCES `geo`.`address` (`id`),
  CONSTRAINT `fk_customer_preferred_store` FOREIGN KEY (`preferred_store_id`) REFERENCES `retail`.`store` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
;

CREATE TABLE `retail`.`copy` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `acquired_on` date DEFAULT NULL,
  `barcode` varchar(40) NOT NULL,
  `status` varchar(20) NOT NULL,
  `film_id` bigint NOT NULL,
  `store_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_copy_barcode` (`barcode`),
  KEY `idx_copy_film_store_status` (`film_id`,`store_id`,`status`),
  KEY `fk_copy_store` (`store_id`),
  CONSTRAINT `fk_copy_film` FOREIGN KEY (`film_id`) REFERENCES `catalog`.`film` (`id`),
  CONSTRAINT `fk_copy_store` FOREIGN KEY (`store_id`) REFERENCES `store` (`id`),
  CONSTRAINT `copy_chk_1` CHECK ((`status` in (_utf8mb4'AVAILABLE',_utf8mb4'RENTED',_utf8mb4'IN_TRANSIT',_utf8mb4'DAMAGED',_utf8mb4'LOST',_utf8mb4'RETIRED')))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
;

CREATE TABLE `retail`.`copy_transfer` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `received_at` datetime(6) DEFAULT NULL,
  `shipped_at` datetime(6) NOT NULL,
  `copy_id` bigint NOT NULL,
  `from_store_id` bigint NOT NULL,
  `requested_by_id` bigint NOT NULL,
  `to_store_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_copy_transfer_copy` (`copy_id`),
  KEY `fk_copy_transfer_from_store` (`from_store_id`),
  KEY `fk_copy_transfer_requested_by` (`requested_by_id`),
  KEY `fk_copy_transfer_to_store` (`to_store_id`),
  CONSTRAINT `fk_copy_transfer_copy` FOREIGN KEY (`copy_id`) REFERENCES `copy` (`id`),
  CONSTRAINT `fk_copy_transfer_from_store` FOREIGN KEY (`from_store_id`) REFERENCES `store` (`id`),
  CONSTRAINT `fk_copy_transfer_requested_by` FOREIGN KEY (`requested_by_id`) REFERENCES `employee` (`id`),
  CONSTRAINT `fk_copy_transfer_to_store` FOREIGN KEY (`to_store_id`) REFERENCES `store` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
;

CREATE TABLE `retail`.`employee` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `active` bit(1) NOT NULL,
  `email` varchar(120) NOT NULL,
  `first_name` varchar(60) NOT NULL,
  `last_name` varchar(60) NOT NULL,
  `password_hash` varchar(100) NOT NULL,
  `phone` varchar(30) DEFAULT NULL,
  `photo_url` varchar(255) DEFAULT NULL,
  `role` varchar(20) NOT NULL,
  `username` varchar(50) NOT NULL,
  `address_id` bigint DEFAULT NULL,
  `store_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_employee_username` (`username`),
  UNIQUE KEY `uk_employee_email` (`email`),
  KEY `fk_employee_address` (`address_id`),
  KEY `fk_employee_store` (`store_id`),
  CONSTRAINT `fk_employee_address` FOREIGN KEY (`address_id`) REFERENCES `geo`.`address` (`id`),
  CONSTRAINT `fk_employee_store` FOREIGN KEY (`store_id`) REFERENCES `store` (`id`),
  CONSTRAINT `employee_chk_1` CHECK ((`role` in (_utf8mb4'OWNER',_utf8mb4'MANAGER',_utf8mb4'CLERK')))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
;

CREATE TABLE `retail`.`payment` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `amount` decimal(10,2) NOT NULL,
  `currency` char(3) NOT NULL,
  `method` varchar(20) NOT NULL,
  `paid_at` datetime(6) NOT NULL,
  `reference` varchar(60) DEFAULT NULL,
  `customer_id` bigint NOT NULL,
  `employee_id` bigint NOT NULL,
  `rental_id` bigint DEFAULT NULL,
  `store_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_payment_paid_at` (`paid_at`),
  KEY `fk_payment_customer` (`customer_id`),
  KEY `fk_payment_employee` (`employee_id`),
  KEY `fk_payment_rental` (`rental_id`),
  KEY `fk_payment_store` (`store_id`),
  CONSTRAINT `fk_payment_customer` FOREIGN KEY (`customer_id`) REFERENCES `crm`.`customer` (`id`),
  CONSTRAINT `fk_payment_employee` FOREIGN KEY (`employee_id`) REFERENCES `employee` (`id`),
  CONSTRAINT `fk_payment_rental` FOREIGN KEY (`rental_id`) REFERENCES `rental` (`id`),
  CONSTRAINT `fk_payment_store` FOREIGN KEY (`store_id`) REFERENCES `store` (`id`),
  CONSTRAINT `payment_chk_1` CHECK ((`method` in (_utf8mb4'CASH',_utf8mb4'CARD',_utf8mb4'MOBILE_MONEY')))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
;

CREATE TABLE `retail`.`rental` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `due_at` datetime(6) NOT NULL,
  `late_fee` decimal(10,2) DEFAULT NULL,
  `late_fee_per_day` decimal(10,2) NOT NULL,
  `price` decimal(10,2) NOT NULL,
  `rented_at` datetime(6) NOT NULL,
  `returned_at` datetime(6) DEFAULT NULL,
  `copy_id` bigint NOT NULL,
  `customer_id` bigint NOT NULL,
  `employee_id` bigint NOT NULL,
  `return_employee_id` bigint DEFAULT NULL,
  `return_store_id` bigint DEFAULT NULL,
  `store_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_rental_customer` (`customer_id`),
  KEY `idx_rental_open` (`copy_id`,`returned_at`),
  KEY `fk_rental_employee` (`employee_id`),
  KEY `fk_rental_return_employee` (`return_employee_id`),
  KEY `fk_rental_return_store` (`return_store_id`),
  KEY `fk_rental_store` (`store_id`),
  CONSTRAINT `fk_rental_copy` FOREIGN KEY (`copy_id`) REFERENCES `copy` (`id`),
  CONSTRAINT `fk_rental_customer` FOREIGN KEY (`customer_id`) REFERENCES `crm`.`customer` (`id`),
  CONSTRAINT `fk_rental_employee` FOREIGN KEY (`employee_id`) REFERENCES `employee` (`id`),
  CONSTRAINT `fk_rental_return_employee` FOREIGN KEY (`return_employee_id`) REFERENCES `employee` (`id`),
  CONSTRAINT `fk_rental_return_store` FOREIGN KEY (`return_store_id`) REFERENCES `store` (`id`),
  CONSTRAINT `fk_rental_store` FOREIGN KEY (`store_id`) REFERENCES `store` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
;

CREATE TABLE `retail`.`rental_rate` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `duration_days` smallint NOT NULL,
  `late_fee_per_day` decimal(10,2) NOT NULL,
  `price` decimal(10,2) NOT NULL,
  `valid_from` date NOT NULL,
  `valid_to` date DEFAULT NULL,
  `film_id` bigint NOT NULL,
  `store_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_rental_rate_store_film_from` (`store_id`,`film_id`,`valid_from`),
  KEY `fk_rental_rate_film` (`film_id`),
  CONSTRAINT `fk_rental_rate_film` FOREIGN KEY (`film_id`) REFERENCES `catalog`.`film` (`id`),
  CONSTRAINT `fk_rental_rate_store` FOREIGN KEY (`store_id`) REFERENCES `store` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
;

CREATE TABLE `retail`.`store` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `code` varchar(20) NOT NULL,
  `currency` char(3) NOT NULL,
  `email` varchar(120) DEFAULT NULL,
  `name` varchar(100) NOT NULL,
  `opened_on` date DEFAULT NULL,
  `phone` varchar(30) DEFAULT NULL,
  `status` varchar(20) NOT NULL,
  `address_id` bigint NOT NULL,
  `manager_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_store_code` (`code`),
  UNIQUE KEY `uk_store_manager` (`manager_id`),
  KEY `fk_store_address` (`address_id`),
  CONSTRAINT `fk_store_address` FOREIGN KEY (`address_id`) REFERENCES `geo`.`address` (`id`),
  CONSTRAINT `fk_store_manager` FOREIGN KEY (`manager_id`) REFERENCES `employee` (`id`),
  CONSTRAINT `store_chk_1` CHECK ((`status` in (_utf8mb4'OPEN',_utf8mb4'TEMPORARILY_CLOSED',_utf8mb4'CLOSED')))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
;

