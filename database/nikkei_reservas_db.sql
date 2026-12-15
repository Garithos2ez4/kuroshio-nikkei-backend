CREATE DATABASE IF NOT EXISTS nikkei_reservas_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE nikkei_reservas_db;
SET NAMES utf8mb4;

CREATE TABLE `usuarios` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `nombre_completo` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  `email` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  `password` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `rol` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'ANFITRION',
  `activo` tinyint(1) NOT NULL DEFAULT '1',
  `creado_en` datetime(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`id`),
  UNIQUE KEY `email` (`email`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
INSERT INTO `usuarios` VALUES (1,'Kenji Takahashi','admin@kuroshio.pe','$2a$10$zPaDq3qI2LDJfFmcqaxWZeGGHP7tCo7/2jXM.6sphNT0T4s1d4QC2','ADMIN',1,'2026-11-28 20:52:37.254421'),(2,'Valeria Mendoza','anfitrion@kuroshio.pe','$2a$10$d9NgFYzyKVHH7T.R5iPdGuEQgMePgBoiHuCvK3XYlbDeJdQy6yhuu','ANFITRION',1,'2026-11-28 20:52:37.290547');

CREATE TABLE `clientes` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `nombre_completo` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  `telefono` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `email` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  `creado_en` datetime(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`id`),
  UNIQUE KEY `email` (`email`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
INSERT INTO `clientes` VALUES (1,'Cliente Demo 1','900000001','cliente1@example.test','2026-11-28 20:50:18.060603'),(2,'Cliente Demo 2','900000002','cliente2@example.test','2026-11-28 20:50:18.060603'),(3,'Cliente Demo 3','900000003','cliente3@example.test','2026-11-28 20:50:18.060603'),(4,'Cliente Demo 4','900000004','cliente4@example.test','2026-11-28 20:50:18.060603'),(5,'Cliente Demo 5','900000005','cliente5@example.test','2026-11-28 20:56:27.458174');

CREATE TABLE `horarios` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `codigo` varchar(25) COLLATE utf8mb4_unicode_ci NOT NULL,
  `turno` varchar(80) COLLATE utf8mb4_unicode_ci NOT NULL,
  `hora_inicio` time NOT NULL,
  `hora_fin` time NOT NULL,
  `duracion_horas` int NOT NULL DEFAULT '2',
  `activo` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id`),
  UNIQUE KEY `codigo` (`codigo`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
INSERT INTO `horarios` VALUES (1,'TURNO-01','12:00 PM - 02:00 PM (Almuerzo Turno 1)','12:00:00','14:00:00',2,1),(2,'TURNO-02','02:00 PM - 04:00 PM (Almuerzo Turno 2)','14:00:00','16:00:00',2,1),(3,'TURNO-03','04:00 PM - 06:00 PM (Tarde Nikkei / Sunset)','16:00:00','18:00:00',2,1),(4,'TURNO-04','06:00 PM - 08:00 PM (Cena Turno 1)','18:00:00','20:00:00',2,1),(5,'TURNO-05','08:00 PM - 10:00 PM (Cena Estelar Omakase)','20:00:00','22:00:00',2,1),(6,'TURNO-06','10:00 PM - 12:00 AM (Cena Nocturna)','22:00:00','00:00:00',2,1);

CREATE TABLE `mesas` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `codigo` varchar(25) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ambiente` varchar(60) COLLATE utf8mb4_unicode_ci NOT NULL,
  `capacidad` int NOT NULL,
  `ubicacion` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  `disponible` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id`),
  UNIQUE KEY `codigo` (`codigo`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
INSERT INTO `mesas` VALUES (1,'OMAKASE-01','Barra Omakase',2,'Frente al Itamae — Zona Central',1),(2,'OMAKASE-02','Barra Omakase',4,'Esquina Barra Fría',1),(3,'SALON-01','Salón Principal',4,'Ventanal Miraflores',1),(4,'SALON-02','Salón Principal',6,'Salón Central',1),(5,'TERRAZA-01','Terraza Nikkei',4,'Jardín Zen Exterior',1),(6,'TATAMI-01','Privado Tatami',8,'Salón Privado Segundo Nivel',1);

CREATE TABLE `platos` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `codigo` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `nombre` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `descripcion` varchar(300) COLLATE utf8mb4_unicode_ci NOT NULL,
  `piezas` int NOT NULL DEFAULT '10',
  `precio` decimal(10,2) NOT NULL,
  `categoria` varchar(60) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'Rolls Nikkei',
  `disponible` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id`),
  UNIQUE KEY `codigo` (`codigo`),
  UNIQUE KEY `nombre` (`nombre`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
INSERT INTO `platos` VALUES (1,'NIK-01','Roll Acevichados','Envuelto en panko, relleno de palta, queso crema y camote en topping acevichado.',10,85.90,'Rolls Nikkei',1),(2,'NIK-02','Norteño Roll','Arroz verde relleno de queso crema, pimientos salteados y cebollín, envuelto en panko.',10,69.90,'Rolls Nikkei',1),(3,'NIK-03','Asaltado Roll','Relleno de queso crema, cebollín y pimentón, envuelto en sésamo tostado acompañado de topping de lomo saltado y papas al hilo.',10,75.90,'Rolls Nikkei',1),(4,'NIK-04','Pepe Roll','Envuelto en sésamo tostado, relleno de camarón Furai, champiñón y cebollín con lomo a las 4 pimientas.',10,71.90,'Rolls Nikkei',1),(5,'NIK-05','Avocado Tori','Envuelto en palta, relleno de queso crema, pollo teriyaki y cebollín.',10,74.90,'Rolls Nikkei',1),(6,'NIK-06','Macho Roll','Envuelto en salmón flambeado, relleno de camarón, palta y cebollín.',10,78.90,'Rolls Nikkei',1),(7,'NIK-07','Carretillero Acevichado','Envuelto en salmón, relleno de camarón al panko, palta y cebolla crocante, bañado en salsa acevichada.',10,79.90,'Rolls Nikkei',1),(8,'NIK-08','Tar Tar Roll','Envuelto en palta, relleno de queso crema, cebolla crocante y pimentón, acompañado de topping tar-tar de salmón.',10,68.90,'Rolls Nikkei',1),(9,'NIK-09','Furai Champ','Envuelto en panko, relleno de camarón Furai, champiñón y queso crema.',10,76.90,'Rolls Nikkei',1),(10,'NIK-10','Apasionado Roll','Envuelto en panko, relleno de salmón, queso crema y cebollín, bañado en salsa de maracuyá.',10,79.90,'Rolls Nikkei',1),(11,'NIK-11','Olivar Roll','Envuelto en palta, relleno de cebolla crocante, queso crema y camarón acompañado en salsa al olivo.',10,75.90,'Rolls Nikkei',1);

CREATE TABLE `reservas` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `codigo_reserva` varchar(25) COLLATE utf8mb4_unicode_ci NOT NULL,
  `fecha_reserva` date NOT NULL,
  `cliente_id` bigint NOT NULL,
  `mesa_id` bigint NOT NULL,
  `horario_id` bigint NOT NULL,
  `usuario_id` bigint DEFAULT NULL,
  `bloque_activo` bit(1) DEFAULT b'1',
  `creado_en` datetime(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`id`),
  UNIQUE KEY `codigo_reserva` (`codigo_reserva`),
  UNIQUE KEY `uk_reserva_bloque_activo` (`mesa_id`,`fecha_reserva`,`horario_id`,`bloque_activo`),
  KEY `fk_reservas_cliente` (`cliente_id`),
  KEY `fk_reservas_horario` (`horario_id`),
  KEY `fk_reservas_usuario` (`usuario_id`),
  CONSTRAINT `fk_reservas_cliente` FOREIGN KEY (`cliente_id`) REFERENCES `clientes` (`id`),
  CONSTRAINT `fk_reservas_horario` FOREIGN KEY (`horario_id`) REFERENCES `horarios` (`id`),
  CONSTRAINT `fk_reservas_mesa` FOREIGN KEY (`mesa_id`) REFERENCES `mesas` (`id`),
  CONSTRAINT `fk_reservas_usuario` FOREIGN KEY (`usuario_id`) REFERENCES `usuarios` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
INSERT INTO `reservas` (`id`,`codigo_reserva`,`fecha_reserva`,`cliente_id`,`mesa_id`,`horario_id`,`usuario_id`,`creado_en`) VALUES (1,'NIK-2026-1001','2026-11-29',1,1,5,1,'2026-11-28 20:52:37.417634'),(2,'NIK-2026-1002','2026-11-29',2,3,1,1,'2026-11-28 20:52:37.424952'),(3,'NIK-2026-1003','2026-11-30',3,4,6,1,'2026-11-28 20:52:37.429076'),(4,'NIK-2026-1004','2026-11-27',4,2,4,1,'2026-11-28 20:52:37.433074'),(5,'NIK-2026-BDA65F','2026-11-30',5,3,6,1,'2026-11-28 20:56:27.477169');

CREATE TABLE `detalle_reservas` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `reserva_id` bigint NOT NULL,
  `plato_id` bigint DEFAULT NULL,
  `numero_personas` int NOT NULL,
  `experiencia_nikkei` varchar(80) COLLATE utf8mb4_unicode_ci NOT NULL,
  `notas_especiales` varchar(300) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `estado` enum('CANCELADA','COMPLETADA','CONFIRMADA','PENDIENTE') COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `reserva_id` (`reserva_id`),
  KEY `fk_detalle_plato` (`plato_id`),
  CONSTRAINT `fk_detalle_plato` FOREIGN KEY (`plato_id`) REFERENCES `platos` (`id`),
  CONSTRAINT `fk_detalle_reserva` FOREIGN KEY (`reserva_id`) REFERENCES `reservas` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
INSERT INTO `detalle_reservas` VALUES (1,1,1,2,'Menú Omakase','Aniversario, sin mariscos crudos para uno de los comensales.','CONFIRMADA'),(2,2,3,4,'Carta Nikkei','Almuerzo ejecutivo, mesa cerca del ventanal.','PENDIENTE'),(3,3,7,6,'Degustación Tiraditos','Celebración de cumpleaños con maridaje de pisco y sake.','CONFIRMADA'),(4,4,6,4,'Sushi Bar','Cliente frecuente, preferencia por nigiris flambeados.','COMPLETADA'),(5,5,5,2,'Carta Nikkei','CUMPLEAÑOS','PENDIENTE');

UPDATE reservas r JOIN detalle_reservas d ON d.reserva_id = r.id SET r.bloque_activo = NULL WHERE d.estado = 'CANCELADA';
