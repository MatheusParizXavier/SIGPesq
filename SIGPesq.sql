-- MySQL dump 10.13  Distrib 8.0.44, for Win64 (x86_64)
--
-- Host: localhost    Database: SIGPesq
-- ------------------------------------------------------
-- Server version	8.0.44

CREATE DATABASE `SIGPesq` 

USE `SIGPesq`;

DROP TABLE IF EXISTS `agencia_financiadora`;

CREATE TABLE `agencia_financiadora` (
  `codigoAgencia` int NOT NULL AUTO_INCREMENT,
  `nome` varchar(50) NOT NULL,
  PRIMARY KEY (`codigoAgencia`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

LOCK TABLES `agencia_financiadora` WRITE;

INSERT INTO `agencia_financiadora` VALUES (1,'CNPq'),(2,'FAPES'),(3,'CAPES');
UNLOCK TABLES;

DROP TABLE IF EXISTS `aporte`;

CREATE TABLE `aporte` (
  `IDfinanciamento` int NOT NULL,
  `codigoProjeto` int NOT NULL,
  `valorAporte` double NOT NULL,
  PRIMARY KEY (`IDfinanciamento`,`codigoProjeto`),
  KEY `fk_aporte_projeto` (`codigoProjeto`),
  CONSTRAINT `fk_aporte_financ` FOREIGN KEY (`IDfinanciamento`) REFERENCES `financiamento` (`IDfinanciamento`),
  CONSTRAINT `fk_aporte_projeto` FOREIGN KEY (`codigoProjeto`) REFERENCES `projeto` (`codigoProjeto`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

LOCK TABLES `aporte` WRITE;
INSERT INTO `aporte` VALUES (1,1,8400);
UNLOCK TABLES;

DROP TABLE IF EXISTS `financiamento`;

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

LOCK TABLES `financiamento` WRITE;
INSERT INTO `financiamento` VALUES (1,1,'Bolsa de Iniciação Científica',8400,'2026-02-01','2026-12-31'),(2,3,'TESTE',300000,'2004-02-02','2006-01-08');
UNLOCK TABLES;

DROP TABLE IF EXISTS `participantes`;
CREATE TABLE `participantes` (
  `cpf` varchar(11) NOT NULL,
  `nome` varchar(50) NOT NULL,
  `email_institucional` varchar(100) NOT NULL,
  `tipo` char(1) NOT NULL,
  `departamento` varchar(50) DEFAULT NULL,
  PRIMARY KEY (`cpf`),
  UNIQUE KEY `email_institucional` (`email_institucional`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

LOCK TABLES `participantes` WRITE;
INSERT INTO `participantes` VALUES ('11122233344','Prof. João Silva','joao.silva@ufnes.br','D','Computação'),('20437540735','Lucas Silva Torres Marçal','lucas.silva@ufes.br','A',NULL),('55566677788','Maria Souza Silva','maria.s.silva@ufes.br','A','Computação'),('99900011122','Carlos Pereira','carlos.p@ufnes.br','T','Laboratório');
UNLOCK TABLES;

DROP TABLE IF EXISTS `producao_cientifica`;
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

LOCK TABLES `producao_cientifica` WRITE;
INSERT INTO `producao_cientifica` VALUES (1,1,'Análise de Sinais Ultrassônicos em Coffea canephora','Artigo','Prof. João Silva, Maria Souza','2026-10-15');
UNLOCK TABLES;

DROP TABLE IF EXISTS `projeto`;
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

LOCK TABLES `projeto` WRITE;
INSERT INTO `projeto` VALUES (1,'Monitoramento Bioacústico de Plantas','Detecção de stress hídrico via ultrassom','2026-01-15','2026-12-15','A','11122233344'),(2,'Redes IoT para Agricultura','Aplicação de sensores em estufas','2026-03-01','2027-03-01','A','11122233344'),(3,'teste','asdasda','2004-08-08','2006-02-01','E','11122233344');
UNLOCK TABLES;

DROP TABLE IF EXISTS `uniao_participante`;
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

LOCK TABLES `uniao_participante` WRITE;
INSERT INTO `uniao_participante` VALUES (1,'11122233344','Coordenador','2026-01-15','2026-12-15'),(1,'55566677788','Bolsista','2026-02-01','2026-11-30'),(2,'99900011122','Apoio Técnico','2026-03-01','2027-03-01');
UNLOCK TABLES;
