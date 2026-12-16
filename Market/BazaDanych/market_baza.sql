-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Dec 16, 2026 at 09:30 AM
-- Wersja serwera: 10.4.32-MariaDB
-- Wersja PHP: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `market_baza`
--
CREATE DATABASE IF NOT EXISTS `market_baza` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `market_baza`;

DELIMITER $$
--
-- Procedury
--
DROP PROCEDURE IF EXISTS `DEV_doladuj_portfel`$$
CREATE DEFINER=`root`@`localhost` PROCEDURE `DEV_doladuj_portfel` (IN `p_login` VARCHAR(50), IN `p_kwota` DECIMAL(10,2))   BEGIN
    DECLARE v_portfel INT DEFAULT NULL;
    DECLARE v_exists INT DEFAULT 0;
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    IF p_kwota IS NULL OR p_kwota <= 0 OR p_kwota > 1000000.00 THEN
       SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Nieprawidlowa kwota testowa';
    END IF;

    START TRANSACTION;
    SELECT p.id_portfela INTO v_portfel
    FROM portfele p JOIN uzytkownicy u ON u.id_uzytkownika=p.id_uzytkownika
    WHERE u.login=p_login LIMIT 1 FOR UPDATE;

    IF v_portfel IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Nie znaleziono portfela dla loginu';
    END IF;

    UPDATE portfele SET saldo=saldo+p_kwota WHERE id_portfela=v_portfel;
    IF ROW_COUNT() <> 1 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Nie zapisano salda';
    END IF;

    INSERT INTO transakcje_bankowe(id_portfela,nr_konta,typ,kwota,status,data)
    VALUES(v_portfel,NULL,'TEST_CREDIT',p_kwota,'COMPLETED',NOW());

    COMMIT;
END$$

DELIMITER ;

-- --------------------------------------------------------

--
-- Struktura tabeli dla tabeli `ogloszenia`
--

DROP TABLE IF EXISTS `ogloszenia`;
CREATE TABLE `ogloszenia` (
  `id_ogloszenia` int(11) NOT NULL,
  `tytul` varchar(100) NOT NULL,
  `opis` varchar(300) DEFAULT NULL,
  `kategoria` varchar(30) DEFAULT NULL,
  `cena` decimal(10,2) NOT NULL,
  `id_uzytkownika` int(11) NOT NULL,
  `adres_zdjecia` varchar(150) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `ogloszenia`
--

INSERT INTO `ogloszenia` (`id_ogloszenia`, `tytul`, `opis`, `kategoria`, `cena`, `id_uzytkownika`, `adres_zdjecia`) VALUES
(41, 'Laptop Lenovo', 'Laptop Lenovo IdeaPad, dobry stan, 8GB RAM', 'Elektronika', 1800.00, 1, NULL),
(42, 'Telefon Samsung', 'Samsung Galaxy S21, sprawny, bez uszkodzen', 'Elektronika', 1200.00, 1, NULL),
(43, 'Rower MTB', 'Rower gorski, aluminiowa rama, rozmiar L', 'Sport', 1500.00, 1, NULL),
(44, 'Biurko drewniane', 'Solidne biurko do pracy, kolor dab', 'Dom', 450.00, 1, NULL),
(45, 'Konsola PS5', 'PlayStation 5, pad i komplet kabli', 'Elektronika', 2200.00, 1, NULL),
(46, 'Kurtka zimowa', 'Kurtka meska, rozmiar XL, stan bardzo dobry', 'Odziez', 250.00, 1, NULL),
(47, 'Sluchawki Sony', 'Bezprzewodowe sluchawki Sony z redukcja szumow', 'Elektronika', 600.00, 1, NULL),
(48, 'Buty sportowe', 'Buty Nike, rozmiar 43, malo uzywane', 'Odziez', 300.00, 1, NULL),
(49, 'Monitor LG', 'Monitor LG 27 cali, rozdzielczosc Full HD', 'Elektronika', 700.00, 1, NULL),
(50, 'Ekspres do kawy', 'Automatyczny ekspres do kawy, sprawny', 'Dom', 900.00, 1, NULL),
(51, 'Plecak turystyczny', 'Plecak o pojemnosci 40 litrow', 'Sport', 180.00, 1, NULL),
(52, 'Smartwatch', 'Zegarek inteligentny Xiaomi, stan dobry', 'Elektronika', 350.00, 1, NULL),
(53, 'Stol ogrodowy', 'Stol ogrodowy z drewna, dla 6 osob', 'Dom', 800.00, 1, NULL),
(54, 'Spodnie jeansowe', 'Spodnie meskie, rozmiar 32, kolor niebieski', 'Odziez', 100.00, 1, NULL),
(55, 'Klawiatura mechaniczna', 'Klawiatura gamingowa RGB, sprawna', 'Elektronika', 250.00, 1, NULL),
(56, 'Hulajnoga', 'Hulajnoga miejska, skladana', 'Sport', 400.00, 1, NULL),
(57, 'Lampa biurkowa', 'Lampa LED z regulacja jasnosci', 'Dom', 90.00, 1, NULL),
(58, 'Aparat Canon', 'Aparat cyfrowy Canon z obiektywem', 'Elektronika', 1400.00, 1, NULL),
(59, 'Walizka podrozna', 'Duza walizka na kolkach', 'Inne', 220.00, 1, NULL),
(60, 'Glosnik JBL', 'Glosnik Bluetooth JBL, bardzo dobry stan', 'Elektronika', 300.00, 4, '60.jpg');

-- --------------------------------------------------------

--
-- Struktura tabeli dla tabeli `portfele`
--

DROP TABLE IF EXISTS `portfele`;
CREATE TABLE `portfele` (
  `id_portfela` int(11) NOT NULL,
  `saldo` decimal(10,2) NOT NULL DEFAULT 0.00,
  `id_uzytkownika` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `portfele`
--

INSERT INTO `portfele` (`id_portfela`, `saldo`, `id_uzytkownika`) VALUES
(1, 1500.00, 1),
(2, 500.00, 2),
(3, 0.00, 3),
(4, 3500.00, 4);

-- --------------------------------------------------------

--
-- Struktura tabeli dla tabeli `tokeny_resetowania_hasla`
--

DROP TABLE IF EXISTS `tokeny_resetowania_hasla`;
CREATE TABLE `tokeny_resetowania_hasla` (
  `id_tokenu` bigint(20) NOT NULL,
  `id_uzytkownika` int(11) NOT NULL,
  `token_hash` char(64) NOT NULL,
  `data_wygasniecia` datetime NOT NULL,
  `data_wykorzystania` datetime DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `tokeny_resetowania_hasla`
--

INSERT INTO `tokeny_resetowania_hasla` (`id_tokenu`, `id_uzytkownika`, `token_hash`, `data_wygasniecia`, `data_wykorzystania`) VALUES
(1, 1, '0c1dd71228da944fa1dbd85cefc844730e706ed51fc21d3dcb734a358696bd0f', '2026-12-16 09:43:23', NULL),
(2, 1, 'a404951b92b2a9baa19e3cef78ef9fe68af88be5e965ba041f5e063045620e22', '2026-12-16 09:43:26', NULL);

-- --------------------------------------------------------

--
-- Struktura tabeli dla tabeli `transakcje_bankowe`
--

DROP TABLE IF EXISTS `transakcje_bankowe`;
CREATE TABLE `transakcje_bankowe` (
  `id_transakcji` int(11) NOT NULL,
  `id_portfela` int(11) NOT NULL,
  `nr_konta` varchar(50) DEFAULT NULL,
  `typ` varchar(30) NOT NULL,
  `kwota` decimal(10,2) NOT NULL,
  `status` varchar(30) NOT NULL,
  `data` datetime NOT NULL,
  `bank_transaction_id` varchar(100) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `transakcje_bankowe`
--

INSERT INTO `transakcje_bankowe` (`id_transakcji`, `id_portfela`, `nr_konta`, `typ`, `kwota`, `status`, `data`, `bank_transaction_id`) VALUES
(1, 2, NULL, 'TEST_CREDIT', 500.00, 'COMPLETED', '2026-12-16 08:57:56', NULL),
(2, 4, NULL, 'WPLATA', 200.00, 'PENDING', '2026-12-16 08:58:11', NULL),
(3, 4, NULL, 'TEST_CREDIT', 5000.00, 'COMPLETED', '2026-12-16 09:01:04', NULL);

-- --------------------------------------------------------

--
-- Struktura tabeli dla tabeli `transakcje_portfelowe`
--

DROP TABLE IF EXISTS `transakcje_portfelowe`;
CREATE TABLE `transakcje_portfelowe` (
  `id_transakcji` int(11) NOT NULL,
  `id_nadawcy` int(11) NOT NULL,
  `id_odbiorcy` int(11) NOT NULL,
  `kwota` decimal(10,2) NOT NULL,
  `status` varchar(30) NOT NULL,
  `data` datetime NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `transakcje_portfelowe`
--

INSERT INTO `transakcje_portfelowe` (`id_transakcji`, `id_nadawcy`, `id_odbiorcy`, `kwota`, `status`, `data`) VALUES
(1, 4, 1, 1800.00, 'COMPLETED', '2026-12-16 09:01:17'),
(2, 1, 4, 300.00, 'COMPLETED', '2026-12-16 09:30:23');

-- --------------------------------------------------------

--
-- Struktura tabeli dla tabeli `uzytkownicy`
--

DROP TABLE IF EXISTS `uzytkownicy`;
CREATE TABLE `uzytkownicy` (
  `id_uzytkownika` int(11) NOT NULL,
  `imie` varchar(30) NOT NULL,
  `nazwisko` varchar(30) NOT NULL,
  `login` varchar(50) NOT NULL,
  `haslo` varchar(255) NOT NULL,
  `email` varchar(50) NOT NULL,
  `czy_admin` tinyint(1) NOT NULL DEFAULT 0,
  `session_version` bigint(20) NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `uzytkownicy`
--

INSERT INTO `uzytkownicy` (`id_uzytkownika`, `imie`, `nazwisko`, `login`, `haslo`, `email`, `czy_admin`, `session_version`) VALUES
(1, 'Igor', 'Pergół', 'Igor', '$2a$10$JrQveVXlaLkxxSwdZdBYI..xgBH4bvJnBmbOeylbkpzoe9N4d0eT2', 'igor.pergol@tm1.edu.pl', 0, 0),
(2, 'test', 'test', 'tester', '$2a$10$t9jDlbqVi106QNMI5rXCy.umaE0cmp5kZEE3VRXFDbjLH1rjJE/fm', 'test.test.@gmailo.com', 0, 0),
(3, 'Jan', 'Testowy', 'testportfel1', '$2a$10$bUZPsBcki..a4GPLkmT.E.txT/n5FaR64p/IRA3F27l5pz2fkIxMy', 'testportfel1@example.com', 0, 0),
(4, 'wiktor', 'Mariański', 'wiktor', '$2a$10$gqne1uy00E5sa2V3M18eDebtP9qhqKpuXM5x8c11eVKnf90gSeMtq', 'viktor.marianski1@gmail.com', 0, 0);

-- --------------------------------------------------------

--
-- Struktura tabeli dla tabeli `zamowienia`
--

DROP TABLE IF EXISTS `zamowienia`;
CREATE TABLE `zamowienia` (
  `id_zamowienia` int(11) NOT NULL,
  `id_transakcji` int(11) NOT NULL,
  `id_ogloszenia` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `zamowienia`
--

INSERT INTO `zamowienia` (`id_zamowienia`, `id_transakcji`, `id_ogloszenia`) VALUES
(1, 1, 41),
(2, 2, 60);

--
-- Indeksy dla zrzutów tabel
--

--
-- Indeksy dla tabeli `ogloszenia`
--
ALTER TABLE `ogloszenia`
  ADD PRIMARY KEY (`id_ogloszenia`),
  ADD KEY `fk_ogloszenia_uzytkownicy` (`id_uzytkownika`);

--
-- Indeksy dla tabeli `portfele`
--
ALTER TABLE `portfele`
  ADD PRIMARY KEY (`id_portfela`),
  ADD UNIQUE KEY `id_uzytkownika` (`id_uzytkownika`);

--
-- Indeksy dla tabeli `tokeny_resetowania_hasla`
--
ALTER TABLE `tokeny_resetowania_hasla`
  ADD PRIMARY KEY (`id_tokenu`),
  ADD UNIQUE KEY `uq_reset_token_hash` (`token_hash`),
  ADD KEY `idx_reset_user` (`id_uzytkownika`);

--
-- Indeksy dla tabeli `transakcje_bankowe`
--
ALTER TABLE `transakcje_bankowe`
  ADD PRIMARY KEY (`id_transakcji`),
  ADD UNIQUE KEY `uq_bank_transaction_id` (`bank_transaction_id`),
  ADD KEY `fk_transakcje_bankowe_portfele` (`id_portfela`);

--
-- Indeksy dla tabeli `transakcje_portfelowe`
--
ALTER TABLE `transakcje_portfelowe`
  ADD PRIMARY KEY (`id_transakcji`),
  ADD KEY `fk_transakcje_portfelowe_nadawca` (`id_nadawcy`),
  ADD KEY `fk_transakcje_portfelowe_odbiorca` (`id_odbiorcy`);

--
-- Indeksy dla tabeli `uzytkownicy`
--
ALTER TABLE `uzytkownicy`
  ADD PRIMARY KEY (`id_uzytkownika`),
  ADD UNIQUE KEY `login` (`login`),
  ADD UNIQUE KEY `email` (`email`);

--
-- Indeksy dla tabeli `zamowienia`
--
ALTER TABLE `zamowienia`
  ADD PRIMARY KEY (`id_zamowienia`),
  ADD UNIQUE KEY `id_transakcji` (`id_transakcji`),
  ADD UNIQUE KEY `uq_zamowienia_ogloszenie` (`id_ogloszenia`),
  ADD KEY `fk_zamowienia_ogloszenia` (`id_ogloszenia`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `ogloszenia`
--
ALTER TABLE `ogloszenia`
  MODIFY `id_ogloszenia` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=61;

--
-- AUTO_INCREMENT for table `portfele`
--
ALTER TABLE `portfele`
  MODIFY `id_portfela` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT for table `tokeny_resetowania_hasla`
--
ALTER TABLE `tokeny_resetowania_hasla`
  MODIFY `id_tokenu` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT for table `transakcje_bankowe`
--
ALTER TABLE `transakcje_bankowe`
  MODIFY `id_transakcji` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT for table `transakcje_portfelowe`
--
ALTER TABLE `transakcje_portfelowe`
  MODIFY `id_transakcji` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT for table `uzytkownicy`
--
ALTER TABLE `uzytkownicy`
  MODIFY `id_uzytkownika` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT for table `zamowienia`
--
ALTER TABLE `zamowienia`
  MODIFY `id_zamowienia` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `ogloszenia`
--
ALTER TABLE `ogloszenia`
  ADD CONSTRAINT `fk_ogloszenia_uzytkownicy` FOREIGN KEY (`id_uzytkownika`) REFERENCES `uzytkownicy` (`id_uzytkownika`);

--
-- Constraints for table `portfele`
--
ALTER TABLE `portfele`
  ADD CONSTRAINT `fk_portfele_uzytkownicy` FOREIGN KEY (`id_uzytkownika`) REFERENCES `uzytkownicy` (`id_uzytkownika`);

--
-- Constraints for table `tokeny_resetowania_hasla`
--
ALTER TABLE `tokeny_resetowania_hasla`
  ADD CONSTRAINT `fk_reset_user` FOREIGN KEY (`id_uzytkownika`) REFERENCES `uzytkownicy` (`id_uzytkownika`);

--
-- Constraints for table `transakcje_bankowe`
--
ALTER TABLE `transakcje_bankowe`
  ADD CONSTRAINT `fk_transakcje_bankowe_portfele` FOREIGN KEY (`id_portfela`) REFERENCES `portfele` (`id_portfela`);

--
-- Constraints for table `transakcje_portfelowe`
--
ALTER TABLE `transakcje_portfelowe`
  ADD CONSTRAINT `fk_transakcje_portfelowe_nadawca` FOREIGN KEY (`id_nadawcy`) REFERENCES `portfele` (`id_portfela`),
  ADD CONSTRAINT `fk_transakcje_portfelowe_odbiorca` FOREIGN KEY (`id_odbiorcy`) REFERENCES `portfele` (`id_portfela`);

--
-- Constraints for table `zamowienia`
--
ALTER TABLE `zamowienia`
  ADD CONSTRAINT `fk_zamowienia_ogloszenia` FOREIGN KEY (`id_ogloszenia`) REFERENCES `ogloszenia` (`id_ogloszenia`),
  ADD CONSTRAINT `fk_zamowienia_transakcje` FOREIGN KEY (`id_transakcji`) REFERENCES `transakcje_portfelowe` (`id_transakcji`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
