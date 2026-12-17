-- MySQL dump 10.13  Distrib 8.0.46, for Win64 (x86_64)
--
-- Host: localhost    Database: vegan_wax_studio
-- ------------------------------------------------------
-- Server version	8.0.46

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `categoria_insumo`
--

DROP TABLE IF EXISTS `categoria_insumo`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `categoria_insumo` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `nombre` varchar(100) NOT NULL,
  `descripcion` varchar(255) NOT NULL,
  `activo` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_categoria_insumo_nombre` (`nombre`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `categoria_insumo`
--

LOCK TABLES `categoria_insumo` WRITE;
/*!40000 ALTER TABLE `categoria_insumo` DISABLE KEYS */;
INSERT INTO `categoria_insumo` VALUES (1,'Ceras y productos depilatorios','Ceras y productos utilizados durante los tratamientos de depilación',1),(2,'Material desechable','Material de un solo uso para los tratamientos',1),(3,'Higiene y desinfección','Productos para la limpieza e higiene del centro',1),(4,'Protección y cuidado de la piel','Productos para preparar y proteger la piel',1),(5,'Material auxiliar','Utensilios y materiales de apoyo para los tratamientos',1);
/*!40000 ALTER TABLE `categoria_insumo` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `categoria_producto`
--

DROP TABLE IF EXISTS `categoria_producto`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `categoria_producto` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `nombre` varchar(100) NOT NULL,
  `descripcion` varchar(255) NOT NULL,
  `activo` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id`),
  UNIQUE KEY `nombre` (`nombre`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `categoria_producto`
--

LOCK TABLES `categoria_producto` WRITE;
/*!40000 ALTER TABLE `categoria_producto` DISABLE KEYS */;
INSERT INTO `categoria_producto` VALUES (1,'Tratamientos para vellos enquistados','Productos específicos para prevenir y tratar los vellos enquistados y mejorar el cuidado de la piel',1),(2,'Cuidado postdepilatorio','Productos para el cuidado de la piel después de la depilación',1),(3,'Exfoliación y renovación de la piel','Productos para exfoliar y favorecer la renovación de la piel',1),(4,'Cuidado calmante e hidratante','Productos para calmar e hidratar la piel',1),(5,'Prueba Encargado Modificada','Categoría modificada por un usuario encargado',0);
/*!40000 ALTER TABLE `categoria_producto` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `centro`
--

DROP TABLE IF EXISTS `centro`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `centro` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `nombre` varchar(100) NOT NULL,
  `direccion` varchar(255) NOT NULL,
  `telefono` varchar(20) NOT NULL,
  `correo_electronico` varchar(100) NOT NULL,
  `datos_fiscales` varchar(255) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `centro`
--

LOCK TABLES `centro` WRITE;
/*!40000 ALTER TABLE `centro` DISABLE KEYS */;
INSERT INTO `centro` VALUES (1,'Vegan Wax Studio','Avenida Marítima 3','+34600999888','info@veganwaxstudio.com','B12345678');
/*!40000 ALTER TABLE `centro` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `detalle_venta`
--

DROP TABLE IF EXISTS `detalle_venta`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `detalle_venta` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `venta_id` bigint NOT NULL,
  `producto_id` bigint DEFAULT NULL,
  `servicio_depilacion_id` bigint DEFAULT NULL,
  `cantidad` int NOT NULL,
  `precio_unitario` decimal(10,2) NOT NULL,
  `subtotal` decimal(10,2) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_detalle_venta` (`venta_id`),
  KEY `idx_detalle_producto` (`producto_id`),
  KEY `idx_detalle_servicio` (`servicio_depilacion_id`),
  CONSTRAINT `fk_detalle_producto` FOREIGN KEY (`producto_id`) REFERENCES `producto` (`id`),
  CONSTRAINT `fk_detalle_servicio` FOREIGN KEY (`servicio_depilacion_id`) REFERENCES `servicio_depilacion` (`id`),
  CONSTRAINT `fk_detalle_venta` FOREIGN KEY (`venta_id`) REFERENCES `venta` (`id`),
  CONSTRAINT `chk_detalle_cantidad` CHECK ((`cantidad` > 0)),
  CONSTRAINT `chk_detalle_concepto` CHECK ((((`producto_id` is not null) and (`servicio_depilacion_id` is null)) or ((`producto_id` is null) and (`servicio_depilacion_id` is not null)))),
  CONSTRAINT `chk_detalle_precio` CHECK ((`precio_unitario` >= 0)),
  CONSTRAINT `chk_detalle_subtotal` CHECK ((`subtotal` >= 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `detalle_venta`
--

LOCK TABLES `detalle_venta` WRITE;
/*!40000 ALTER TABLE `detalle_venta` DISABLE KEYS */;
/*!40000 ALTER TABLE `detalle_venta` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `material`
--

DROP TABLE IF EXISTS `material`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `material` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `nombre` varchar(100) NOT NULL,
  `descripcion` varchar(255) NOT NULL,
  `marca` varchar(100) NOT NULL,
  `categoria_id` bigint NOT NULL,
  `proveedor_id` bigint NOT NULL,
  `unidad_medida_id` bigint NOT NULL,
  `fecha_caducidad` date DEFAULT NULL,
  `cantidad_disponible` int NOT NULL DEFAULT '0',
  `activo` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id`),
  KEY `fk_material_categoria` (`categoria_id`),
  KEY `fk_material_proveedor` (`proveedor_id`),
  KEY `fk_material_unidad` (`unidad_medida_id`),
  CONSTRAINT `fk_material_categoria` FOREIGN KEY (`categoria_id`) REFERENCES `categoria_insumo` (`id`),
  CONSTRAINT `fk_material_proveedor` FOREIGN KEY (`proveedor_id`) REFERENCES `proveedor` (`id`),
  CONSTRAINT `fk_material_unidad` FOREIGN KEY (`unidad_medida_id`) REFERENCES `unidad_medida` (`id`),
  CONSTRAINT `chk_material_existencias` CHECK ((`cantidad_disponible` >= 0))
) ENGINE=InnoDB AUTO_INCREMENT=18 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `material`
--

LOCK TABLES `material` WRITE;
/*!40000 ALTER TABLE `material` DISABLE KEYS */;
INSERT INTO `material` VALUES (1,'Cera vegana premium','Cera vegana para tratamientos de depilación profesional','Vegan Wax',1,1,2,NULL,75,1),(2,'Papel para camilla precortado','Papel desechable precortado para cubrir la camilla durante los tratamientos','Vegan Wax',2,2,6,NULL,50,1),(3,'Rasuradoras desechables','Rasuradoras de un solo uso para situaciones puntuales durante los tratamientos','Vegan Wax',2,2,1,NULL,100,1),(4,'Toallitas húmedas desinfectantes','Toallitas desinfectantes para limpiar las camillas después de cada tratamiento','Vegan Wax',3,3,6,NULL,50,1),(5,'Guantes blancos de nitrilo S','Guantes blancos de nitrilo para realizar tratamientos de depilación, talla S','Vegan Wax',4,2,7,NULL,10,1),(6,'Guantes blancos de nitrilo M','Guantes blancos de nitrilo para realizar tratamientos de depilación, talla M','Vegan Wax',4,2,7,NULL,10,1),(7,'Guantes blancos de nitrilo L','Guantes blancos de nitrilo para realizar tratamientos de depilación, talla L','Vegan Wax',4,2,7,NULL,10,1),(8,'Aloe vera líquido','Producto líquido para aplicar sobre la piel después de los tratamientos de depilación','Vegan Wax',4,1,4,NULL,7,1),(9,'Aceite limpiador de cera','Aceite para retirar restos de cera de la piel después de la depilación','Vegan Wax',3,1,4,NULL,7,1),(10,'Espátulas tamaño S','Espátulas desechables para tratamientos de depilación, tamaño pequeño','Vegan Wax',5,2,7,NULL,20,1),(11,'Espátulas tamaño M','Espátulas desechables para tratamientos de depilación, tamaño mediano','Vegan Wax',5,2,7,NULL,20,1),(12,'Espátulas tamaño L','Espátulas desechables para tratamientos de depilación, tamaño grande','Vegan Wax',5,2,7,NULL,20,1),(13,'Vasos para cera tamaño S','Vasos desechables para depositar cera durante los tratamientos, tamaño pequeño','Vegan Wax',5,2,7,NULL,200,1),(14,'Vasos para cera tamaño M','Vasos desechables para depositar cera durante los tratamientos, tamaño mediano','Vegan Wax',5,2,7,NULL,200,1),(15,'Vasos para cera tamaño L','Vasos desechables para depositar cera durante los tratamientos, tamaño grande','Vegan Wax',5,2,7,NULL,200,1),(16,'Depiladores de precisión','Utensilios para retirar pelos sueltos durante los tratamientos','Vegan Wax',5,2,1,NULL,50,1),(17,'Tijeras pequeñas','Tijeras pequeñas para cortar pelos durante los tratamientos','Vegan Wax',5,2,1,NULL,50,1);
/*!40000 ALTER TABLE `material` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `perfil`
--

DROP TABLE IF EXISTS `perfil`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `perfil` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `nombre` varchar(50) NOT NULL,
  `descripcion` varchar(255) DEFAULT NULL,
  `activo` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id`),
  UNIQUE KEY `nombre` (`nombre`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `perfil`
--

LOCK TABLES `perfil` WRITE;
/*!40000 ALTER TABLE `perfil` DISABLE KEYS */;
INSERT INTO `perfil` VALUES (1,'Recepcionista','Registra ventas y consulta productos, existencias e informes.',1),(2,'Encargado','Gestiona productos, materiales, proveedores y ventas.',1),(3,'Jefe','Administra el sistema y dispone de todos los permisos.',1);
/*!40000 ALTER TABLE `perfil` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `producto`
--

DROP TABLE IF EXISTS `producto`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `producto` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `codigo_referencia` varchar(50) NOT NULL,
  `nombre` varchar(100) NOT NULL,
  `descripcion` varchar(255) NOT NULL,
  `marca` varchar(100) NOT NULL,
  `precio_venta` decimal(10,2) NOT NULL,
  `categoria_id` bigint NOT NULL,
  `cantidad_disponible` int NOT NULL DEFAULT '0',
  `activo` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_producto_codigo_referencia` (`codigo_referencia`),
  KEY `fk_producto_categoria` (`categoria_id`),
  CONSTRAINT `fk_producto_categoria` FOREIGN KEY (`categoria_id`) REFERENCES `categoria_producto` (`id`),
  CONSTRAINT `chk_producto_existencias` CHECK ((`cantidad_disponible` >= 0)),
  CONSTRAINT `chk_producto_precio` CHECK ((`precio_venta` >= 0))
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `producto`
--

LOCK TABLES `producto` WRITE;
/*!40000 ALTER TABLE `producto` DISABLE KEYS */;
INSERT INTO `producto` VALUES (1,'VWS-PROD-001','Ingrown Hair Serum','Serum para prevenir y tratar los vellos enquistados','Wax in the City',15.90,1,20,1),(2,'VWS-PROD-002','Ingrown Hair Gel','Gel para prevenir y tratar los vellos enquistados','Wax in the City',14.50,1,20,1),(3,'VWS-PROD-003','After Wax Balm','Bálsamo para hidratar y cuidar la piel después de la depilación','Wax in the City',12.90,2,20,1),(4,'VWS-PROD-004','Sensitive Cream Peeling','Crema exfoliante para favorecer la renovación de la piel sensible','Wax in the City',17.50,3,20,1),(5,'VWS-PROD-005','Luffa','Producto exfoliante para favorecer la renovación y el cuidado de la piel','Wax in the City',10.90,3,20,1),(6,'VWS-PROD-006','Soft Soothing Spray','Spray calmante para aliviar e hidratar la piel','Wax in the City',16.50,4,20,1),(7,'VWS-PROD-007','Aloe Vera Spray','Spray de aloe vera para refrescar, calmar e hidratar la piel','Wax in the City',13.50,4,20,1);
/*!40000 ALTER TABLE `producto` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `proveedor`
--

DROP TABLE IF EXISTS `proveedor`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `proveedor` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `nombre` varchar(100) NOT NULL,
  `activo` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_proveedor_nombre` (`nombre`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `proveedor`
--

LOCK TABLES `proveedor` WRITE;
/*!40000 ALTER TABLE `proveedor` DISABLE KEYS */;
INSERT INTO `proveedor` VALUES (1,'Proveedor de productos depilatorios',1),(2,'Proveedor de material desechable',1),(3,'Proveedor de higiene profesional',1);
/*!40000 ALTER TABLE `proveedor` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `servicio_depilacion`
--

DROP TABLE IF EXISTS `servicio_depilacion`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `servicio_depilacion` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `activo` bit(1) NOT NULL,
  `descripcion` varchar(255) NOT NULL,
  `duracion_minutos` int NOT NULL,
  `genero` enum('HOMBRE','MUJER') NOT NULL,
  `nombre` varchar(100) NOT NULL,
  `precio` decimal(10,2) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKlpcx090q2eubiu9ckhmruyps` (`nombre`,`genero`)
) ENGINE=InnoDB AUTO_INCREMENT=71 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `servicio_depilacion`
--

LOCK TABLES `servicio_depilacion` WRITE;
/*!40000 ALTER TABLE `servicio_depilacion` DISABLE KEYS */;
INSERT INTO `servicio_depilacion` VALUES (1,_binary '','Depilación con cera vegana de axilas',15,'MUJER','Axilas',20.00),(2,_binary '','Depilación con cera vegana de brazos completos',30,'MUJER','Brazos completos',38.00),(3,_binary '','Depilación con cera vegana de la parte superior de los brazos',20,'MUJER','Parte superior de los brazos',22.00),(4,_binary '','Depilación con cera vegana de antebrazos',20,'MUJER','Antebrazos',25.00),(5,_binary '','Depilación con cera vegana de cejas',10,'MUJER','Cejas',18.00),(6,_binary '','Depilación con cera vegana de abdomen',15,'MUJER','Abdomen',18.00),(7,_binary '','Depilación con cera vegana de piernas tres cuartos',40,'MUJER','Piernas 3/4',38.00),(8,_binary '','Depilación con cera vegana de ambas piernas',45,'MUJER','Piernas completas',50.00),(9,_binary '','Depilación con cera vegana de muslos',30,'MUJER','Muslos',30.00),(10,_binary '','Depilación con cera vegana de la parte posterior de los muslos',20,'MUJER','Parte posterior de los muslos',16.00),(11,_binary '','Depilación con cera vegana de la cara interna de los muslos',20,'MUJER','Cara interna de los muslos',15.00),(12,_binary '','Depilación con cera vegana de pantorrillas',30,'MUJER','Pantorrillas',29.00),(13,_binary '','Depilación con cera vegana de ingles',15,'MUJER','Ingles',24.00),(14,_binary '','Depilación con cera vegana de ingles con línea',20,'MUJER','Ingles con línea (Strip)',26.00),(15,_binary '','Depilación con cera vegana de ingles tipo tanga',25,'MUJER','Ingles tipo tanga',26.00),(16,_binary '','Depilación brasileña integral con inclusión de línea interglútea',45,'MUJER','Brasileña integral tipo Hollywood',44.00),(17,_binary '','Depilación brasileña tipo Landing Strip con inclusión de línea interglútea',40,'MUJER','Brasileña tipo Landing Strip',44.00),(18,_binary '','Depilación brasileña especial con inclusión de línea interglútea',50,'MUJER','Brasileña especial',49.00),(19,_binary '','Depilación brasileña tipo triángulo con inclusión de línea interglútea',40,'MUJER','Brasileña tipo triángulo',44.00),(20,_binary '','Depilación con cera vegana de pecho',15,'MUJER','Pecho',15.00),(21,_binary '','Depilación con cera vegana de dedos de las manos',10,'MUJER','Dedos de las manos',9.00),(22,_binary '','Depilación con cera vegana de pies',15,'MUJER','Pies',12.00),(23,_binary '','Depilación con cera vegana de cuello',10,'MUJER','Cuello',11.00),(24,_binary '','Depilación con cera vegana de manos',10,'MUJER','Manos',11.00),(25,_binary '','Depilación con cera vegana de mentón',10,'MUJER','Mentón',11.00),(26,_binary '','Depilación con cera vegana de patillas',10,'MUJER','Patillas',12.00),(27,_binary '','Depilación con cera vegana de nuca',10,'MUJER','Nuca',12.00),(28,_binary '','Depilación con cera vegana de nariz',10,'MUJER','Nariz',12.00),(29,_binary '','Depilación con cera vegana de labio superior',10,'MUJER','Labio superior',13.00),(30,_binary '','Depilación con cera vegana de glúteos completos',20,'MUJER','Glúteos completos',25.00),(31,_binary '','Depilación con cera vegana de medio glúteo',15,'MUJER','Medio glúteo',16.00),(32,_binary '','Depilación con cera vegana de línea interglútea',15,'MUJER','Línea interglútea',15.00),(33,_binary '','Depilación con cera vegana de zona lumbar',20,'MUJER','Zona lumbar',20.00),(34,_binary '','Depilación con cera vegana de espalda',35,'MUJER','Espalda',32.00),(35,_binary '','Depilación con cera vegana de espalda y hombros',45,'MUJER','Espalda y hombros',40.00),(36,_binary '','Depilación con cera vegana de espalda, hombros y nuca',50,'MUJER','Espalda, hombros y nuca',45.00),(37,_binary '','Depilación con cera vegana de sienes',10,'MUJER','Sienes',9.00),(38,_binary '','Depilación con cera vegana de hombros',20,'MUJER','Hombros',19.00),(39,_binary '','Depilación con cera vegana de hombros y nuca',25,'MUJER','Hombros y nuca',24.00),(40,_binary '','Depilación con cera vegana de frente',10,'MUJER','Frente',10.00),(41,_binary '','Depilación con cera vegana de mejillas',10,'MUJER','Mejillas',11.00),(42,_binary '','Depilación con cera vegana de dedos de los pies',10,'MUJER','Dedos de los pies',9.00),(43,_binary '','Depilación con cera vegana de axilas',20,'HOMBRE','Axilas',23.00),(44,_binary '','Depilación con cera vegana de brazos completos',40,'HOMBRE','Brazos completos',42.00),(45,_binary '','Depilación con cera vegana de la parte superior de los brazos',30,'HOMBRE','Parte superior de los brazos',29.00),(46,_binary '','Depilación con cera vegana de antebrazos',25,'HOMBRE','Antebrazos',29.00),(47,_binary '','Depilación con cera vegana de cejas',15,'HOMBRE','Cejas',20.00),(48,_binary '','Depilación con cera vegana de abdomen',25,'HOMBRE','Abdomen',28.00),(49,_binary '','Depilación con cera vegana de ambas piernas',60,'HOMBRE','Piernas completas',55.00),(50,_binary '','Depilación brasileña masculina integral tipo Hollywood',60,'HOMBRE','Brasileña masculina tipo Hollywood',54.00),(51,_binary '','Depilación brasileña masculina',50,'HOMBRE','Brasileña masculina',45.00),(52,_binary '','Depilación con cera vegana de pecho',30,'HOMBRE','Pecho',30.00),(53,_binary '','Depilación con cera vegana de dedos de las manos',15,'HOMBRE','Dedos de las manos',12.00),(54,_binary '','Depilación con cera vegana de flancos',20,'HOMBRE','Flancos',20.00),(55,_binary '','Depilación con cera vegana de pies',20,'HOMBRE','Pies',15.00),(56,_binary '','Depilación con cera vegana de cuello',15,'HOMBRE','Cuello',15.00),(57,_binary '','Depilación con cera vegana de manos',15,'HOMBRE','Manos',15.00),(58,_binary '','Depilación con cera vegana de nuca',15,'HOMBRE','Nuca',14.00),(59,_binary '','Depilación con cera vegana de nariz',15,'HOMBRE','Nariz',15.00),(60,_binary '','Depilación con cera vegana de orejas',15,'HOMBRE','Orejas',15.00),(61,_binary '','Depilación con cera vegana de glúteos completos',30,'HOMBRE','Glúteos completos',31.00),(62,_binary '','Depilación con cera vegana de medio glúteo',20,'HOMBRE','Medio glúteo',23.00),(63,_binary '','Depilación con cera vegana de línea interglútea',20,'HOMBRE','Línea interglútea',22.00),(64,_binary '','Depilación con cera vegana de zona lumbar',25,'HOMBRE','Zona lumbar',25.00),(65,_binary '','Depilación con cera vegana de espalda',45,'HOMBRE','Espalda',44.00),(66,_binary '','Depilación con cera vegana de espalda y hombros',55,'HOMBRE','Espalda y hombros',55.00),(67,_binary '','Depilación con cera vegana de espalda, hombros y nuca',65,'HOMBRE','Espalda, hombros y nuca',63.00),(68,_binary '','Depilación con cera vegana de hombros',25,'HOMBRE','Hombros',30.00),(69,_binary '','Depilación con cera vegana de hombros y nuca',35,'HOMBRE','Hombros y nuca',37.00),(70,_binary '','Depilación con cera vegana de dedos de los pies',15,'HOMBRE','Dedos de los pies',11.00);
/*!40000 ALTER TABLE `servicio_depilacion` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `unidad_medida`
--

DROP TABLE IF EXISTS `unidad_medida`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `unidad_medida` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `nombre` varchar(50) NOT NULL,
  `abreviatura` varchar(15) NOT NULL,
  `activo` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_unidad_medida_nombre` (`nombre`),
  UNIQUE KEY `uk_unidad_medida_abreviatura` (`abreviatura`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `unidad_medida`
--

LOCK TABLES `unidad_medida` WRITE;
/*!40000 ALTER TABLE `unidad_medida` DISABLE KEYS */;
INSERT INTO `unidad_medida` VALUES (1,'Unidad','ud',1),(2,'Kilogramo','kg',1),(3,'Gramo','g',1),(4,'Litro','l',1),(5,'Mililitro','ml',1),(6,'Paquete','paq',1),(7,'Caja','caja',1);
/*!40000 ALTER TABLE `unidad_medida` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `usuario`
--

DROP TABLE IF EXISTS `usuario`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `usuario` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `nombre_usuario` varchar(50) NOT NULL,
  `password_hash` varchar(255) NOT NULL,
  `nombre_completo` varchar(100) NOT NULL,
  `perfil_id` bigint NOT NULL,
  `activo` tinyint(1) NOT NULL DEFAULT '1',
  `fecha_creacion` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `nombre_usuario` (`nombre_usuario`),
  KEY `fk_usuario_perfil` (`perfil_id`),
  CONSTRAINT `fk_usuario_perfil` FOREIGN KEY (`perfil_id`) REFERENCES `perfil` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `usuario`
--

LOCK TABLES `usuario` WRITE;
/*!40000 ALTER TABLE `usuario` DISABLE KEYS */;
INSERT INTO `usuario` VALUES (1,'recepcionista','$2a$10$JSk6NknuiVgaWjXtQJS00eJtCPe2U7LjfbiYBWEJctcVc0VwXQvB6','Recepcionista de prueba',1,1,'2026-11-15 10:39:29'),(2,'encargado','$2a$10$/mBoHsf4xjnj27owaHdj6uIQkt..lHOD8lXfaMtS4.SwZfxiPURZO','Encargado de prueba',2,1,'2026-11-15 10:39:29'),(3,'jefe','$2a$10$pbHi7fnVw7SLbudPXMMYTu6V5az1C1m8HWgM.GPdsh1sPU9tzOwmm','Jefe de prueba',3,1,'2026-11-15 10:39:29');
/*!40000 ALTER TABLE `usuario` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `venta`
--

DROP TABLE IF EXISTS `venta`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `venta` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `fecha_venta` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `usuario_id` bigint NOT NULL,
  `importe_total` decimal(10,2) NOT NULL DEFAULT '0.00',
  `estado` enum('BORRADOR','COMPLETADA') NOT NULL DEFAULT 'BORRADOR',
  `metodo_pago` enum('EFECTIVO','TARJETA') DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_venta_usuario` (`usuario_id`),
  CONSTRAINT `fk_venta_usuario` FOREIGN KEY (`usuario_id`) REFERENCES `usuario` (`id`),
  CONSTRAINT `chk_venta_importe` CHECK ((`importe_total` >= 0))
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `venta`
--

LOCK TABLES `venta` WRITE;
/*!40000 ALTER TABLE `venta` DISABLE KEYS */;
INSERT INTO `venta` VALUES (2,'2026-12-12 16:21:12',3,0.00,'BORRADOR',NULL),(3,'2026-12-17 05:39:39',3,0.00,'BORRADOR',NULL);
/*!40000 ALTER TABLE `venta` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-17  6:39:48
