-- MySQL dump 10.13  Distrib 8.0.44, for Win64 (x86_64)
--
-- Host: localhost    Database: SIGPesq
-- ------------------------------------------------------
-- Server version	8.0.44

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Current Database: `SIGPesq`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `SIGPesq` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `SIGPesq`;

--
-- Table structure for table `agencia_financiadora`
--

DROP TABLE IF EXISTS `agencia_financiadora`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `agencia_financiadora` (
  `codigoAgencia` int NOT NULL AUTO_INCREMENT,
  `nome` varchar(50) NOT NULL,
  PRIMARY KEY (`codigoAgencia`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `agencia_financiadora`
--

LOCK TABLES `agencia_financiadora` WRITE;
/*!40000 ALTER TABLE `agencia_financiadora` DISABLE KEYS */;
INSERT INTO `agencia_financiadora` VALUES (1,'CNPq'),(2,'FAPES'),(3,'CAPES');
/*!40000 ALTER TABLE `agencia_financiadora` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `aporte`
--

DROP TABLE IF EXISTS `aporte`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `aporte` (
  `IDfinanciamento` int NOT NULL,
  `codigoProjeto` int NOT NULL,
  `valorAporte` double NOT NULL,
  PRIMARY KEY (`IDfinanciamento`,`codigoProjeto`),
  KEY `fk_aporte_projeto` (`codigoProjeto`),
  CONSTRAINT `fk_aporte_financ` FOREIGN KEY (`IDfinanciamento`) REFERENCES `financiamento` (`IDfinanciamento`),
  CONSTRAINT `fk_aporte_projeto` FOREIGN KEY (`codigoProjeto`) REFERENCES `projeto` (`codigoProjeto`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `aporte`
--

LOCK TABLES `aporte` WRITE;
/*!40000 ALTER TABLE `aporte` DISABLE KEYS */;
INSERT INTO `aporte` VALUES (1,1,8400);
/*!40000 ALTER TABLE `aporte` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `financiamento`
--

DROP TABLE IF EXISTS `financiamento`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `financiamento` (
  `IDfinanciamento` int NOT NULL AUTO_INCREMENT,
  `codigoAgencia` int NOT NULL,
  `tipoFomento` varchar(50) NOT NULL,
  `valorTotal` double NOT NULL,
  `inicioPeriodoVigencia` date NOT NULL,
  `FinalPeriodoVigencia` date NOT NULL,
  PRIMARY KEY (`IDfinanciamento`),
  KEY `fk_financ_agencia` (`codigoAgencia`),
  CONSTRAINT `fk_financ_agencia` FOREIGN KEY (`codigoAgencia`) REFERENCES `agencia_financiadora` (`codigoAgencia`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `financiamento`
--

LOCK TABLES `financiamento` WRITE;
/*!40000 ALTER TABLE `financiamento` DISABLE KEYS */;
INSERT INTO `financiamento` VALUES (1,1,'Bolsa de Iniciação Científica',8400,'2026-02-01','2026-12-31'),(2,3,'TESTE',300000,'2004-02-02','2006-01-08');
/*!40000 ALTER TABLE `financiamento` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `participantes`
--

DROP TABLE IF EXISTS `participantes`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `participantes` (
  `cpf` varchar(11) NOT NULL,
  `nome` varchar(50) NOT NULL,
  `email_institucional` varchar(100) NOT NULL,
  `tipo` char(1) NOT NULL,
  `departamento` varchar(50) DEFAULT NULL,
  PRIMARY KEY (`cpf`),
  UNIQUE KEY `email_institucional` (`email_institucional`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `participantes`
--

LOCK TABLES `participantes` WRITE;
/*!40000 ALTER TABLE `participantes` DISABLE KEYS */;
INSERT INTO `participantes` VALUES ('11122233344','Prof. João Silva','joao.silva@ufnes.br','D','Computação'),('20437540735','Lucas Silva Torres Marçal','lucas.silva@ufes.br','A',NULL),('55566677788','Maria Souza Silva','maria.s.silva@ufes.br','A','Computação'),('99900011122','Carlos Pereira','carlos.p@ufnes.br','T','Laboratório');
/*!40000 ALTER TABLE `participantes` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `producao_cientifica`
--

DROP TABLE IF EXISTS `producao_cientifica`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `producao_cientifica` (
  `codigoProducao` int NOT NULL AUTO_INCREMENT,
  `codigoProjeto` int NOT NULL,
  `titulo` varchar(200) NOT NULL,
  `tipoProducao` varchar(50) NOT NULL,
  `autoria` text NOT NULL,
  `dataPublicacao` date NOT NULL,
  PRIMARY KEY (`codigoProducao`),
  KEY `fk_producao_projeto` (`codigoProjeto`),
  CONSTRAINT `fk_producao_projeto` FOREIGN KEY (`codigoProjeto`) REFERENCES `projeto` (`codigoProjeto`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `producao_cientifica`
--

LOCK TABLES `producao_cientifica` WRITE;
/*!40000 ALTER TABLE `producao_cientifica` DISABLE KEYS */;
INSERT INTO `producao_cientifica` VALUES (1,1,'Análise de Sinais Ultrassônicos em Coffea canephora','Artigo','Prof. João Silva, Maria Souza','2026-10-15');
/*!40000 ALTER TABLE `producao_cientifica` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `projeto`
--

DROP TABLE IF EXISTS `projeto`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `projeto` (
  `codigoProjeto` int NOT NULL AUTO_INCREMENT,
  `titulo` varchar(50) NOT NULL,
  `descricao` text,
  `dataInicio` date NOT NULL,
  `dataConclusao` date DEFAULT NULL,
  `situacaoProjeto` char(1) NOT NULL,
  `cpfCoordenador` varchar(11) NOT NULL,
  PRIMARY KEY (`codigoProjeto`),
  KEY `fk_projeto_coordenador` (`cpfCoordenador`),
  CONSTRAINT `fk_projeto_coordenador` FOREIGN KEY (`cpfCoordenador`) REFERENCES `participantes` (`cpf`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `projeto`
--

LOCK TABLES `projeto` WRITE;
/*!40000 ALTER TABLE `projeto` DISABLE KEYS */;
INSERT INTO `projeto` VALUES (1,'Monitoramento Bioacústico de Plantas','Detecção de stress hídrico via ultrassom','2026-01-15','2026-12-15','A','11122233344'),(2,'Redes IoT para Agricultura','Aplicação de sensores em estufas','2026-03-01','2027-03-01','A','11122233344'),(3,'teste','asdasda','2004-08-08','2006-02-01','E','11122233344');
/*!40000 ALTER TABLE `projeto` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `uniao_participante`
--

DROP TABLE IF EXISTS `uniao_participante`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `uniao_participante` (
  `codigoProjeto` int NOT NULL,
  `cpfParticipante` varchar(11) NOT NULL,
  `funcao` varchar(50) NOT NULL,
  `dataEntrada` date NOT NULL,
  `dataSaida` date DEFAULT NULL,
  PRIMARY KEY (`codigoProjeto`,`cpfParticipante`),
  KEY `fk_uniao_participante` (`cpfParticipante`),
  CONSTRAINT `fk_uniao_participante` FOREIGN KEY (`cpfParticipante`) REFERENCES `participantes` (`cpf`),
  CONSTRAINT `fk_uniao_projeto` FOREIGN KEY (`codigoProjeto`) REFERENCES `projeto` (`codigoProjeto`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `uniao_participante`
--

LOCK TABLES `uniao_participante` WRITE;
/*!40000 ALTER TABLE `uniao_participante` DISABLE KEYS */;
INSERT INTO `uniao_participante` VALUES (1,'11122233344','Coordenador','2026-01-15','2026-12-15'),(1,'55566677788','Bolsista','2026-02-01','2026-11-30'),(2,'99900011122','Apoio Técnico','2026-03-01','2027-03-01');
/*!40000 ALTER TABLE `uniao_participante` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-11-29 15:42:35
