-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Dec 15, 2026 at 01:24 PM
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

-- --------------------------------------------------------

--
-- Struktura tabeli dla tabeli `ogloszenia`
--

CREATE TABLE `ogloszenia` (
  `id_ogloszenia` int(11) NOT NULL,
  `tytul` varchar(100) NOT NULL,
  `opis` varchar(300) DEFAULT NULL,
  `kategoria` varchar(30) DEFAULT NULL,
  `cena` decimal(10,2) NOT NULL,
  `id_uzytkownika` int(11) NOT NULL,
  `adres_zdjecia` varchar(150) DEFAULT NULL
) ;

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
(60, 'Glosnik JBL', 'Glosnik Bluetooth JBL, bardzo dobry stan', 'Elektronika', 300.00, 1, NULL);

-- --------------------------------------------------------

--
-- Struktura tabeli dla tabeli `portfele`
--

CREATE TABLE `portfele` (
  `id_portfela` int(11) NOT NULL,
  `saldo` decimal(10,2) NOT NULL DEFAULT 0.00,
  `id_uzytkownika` int(11) NOT NULL
) ;

--
-- Dumping data for table `portfele`
--

INSERT INTO `portfele` (`id_portfela`, `saldo`, `id_uzytkownika`) VALUES
(1, 0.00, 1),
(2, 0.00, 2);

-- --------------------------------------------------------

--
-- Struktura tabeli dla tabeli `transakcje_bankowe`
--

CREATE TABLE `transakcje_bankowe` (
  `id_transakcji` int(11) NOT NULL,
  `id_portfela` int(11) NOT NULL,
  `nr_konta` varchar(50) DEFAULT NULL,
  `typ` varchar(30) NOT NULL,
  `kwota` decimal(10,2) NOT NULL,
  `status` varchar(30) NOT NULL,
  `data` datetime NOT NULL
) ;

-- --------------------------------------------------------

--
-- Struktura tabeli dla tabeli `transakcje_portfelowe`
--

CREATE TABLE `transakcje_portfelowe` (
  `id_transakcji` int(11) NOT NULL,
  `id_nadawcy` int(11) NOT NULL,
  `id_odbiorcy` int(11) NOT NULL,
  `kwota` decimal(10,2) NOT NULL,
  `status` varchar(30) NOT NULL,
  `data` datetime NOT NULL
) ;

-- --------------------------------------------------------

--
-- Struktura tabeli dla tabeli `uzytkownicy`
--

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
(2, 'test', 'test', 'tester', '$2a$10$t9jDlbqVi106QNMI5rXCy.umaE0cmp5kZEE3VRXFDbjLH1rjJE/fm', 'test.test.@gmailo.com', 0, 0);

-- --------------------------------------------------------

--
-- Struktura tabeli dla tabeli `zamowienia`
--

CREATE TABLE `zamowienia` (
  `id_zamowienia` int(11) NOT NULL,
  `id_transakcji` int(11) NOT NULL,
  `id_ogloszenia` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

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
-- Indeksy dla tabeli `transakcje_bankowe`
--
ALTER TABLE `transakcje_bankowe`
  ADD PRIMARY KEY (`id_transakcji`),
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
  MODIFY `id_ogloszenia` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `portfele`
--
ALTER TABLE `portfele`
  MODIFY `id_portfela` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `transakcje_bankowe`
--
ALTER TABLE `transakcje_bankowe`
  MODIFY `id_transakcji` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `transakcje_portfelowe`
--
ALTER TABLE `transakcje_portfelowe`
  MODIFY `id_transakcji` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `uzytkownicy`
--
ALTER TABLE `uzytkownicy`
  MODIFY `id_uzytkownika` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT for table `zamowienia`
--
ALTER TABLE `zamowienia`
  MODIFY `id_zamowienia` int(11) NOT NULL AUTO_INCREMENT;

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
