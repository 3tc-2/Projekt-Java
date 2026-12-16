-- Zrób backup przed wykonaniem. Wykonuj ALTER tylko gdy nie ma już kolumn / indeksów.
USE Market_Baza;
-- 1) Wymagane dla zdjęć (tylko gdy brak tej kolumny):
-- ALTER TABLE Ogloszenia ADD COLUMN adres_zdjecia VARCHAR(255) NULL;
-- 2) Wymagane dla odwoływania sesji po zmianie hasła (gdy brak):
-- ALTER TABLE Uzytkownicy ADD COLUMN session_version BIGINT NOT NULL DEFAULT 0;
-- 3) Wymagane dla bankowego webhooka w przyszłości (gdy brak):
-- ALTER TABLE Transakcje_Bankowe ADD COLUMN bank_transaction_id VARCHAR(100) NULL;
-- CREATE UNIQUE INDEX uq_bank_transaction_id ON Transakcje_Bankowe(bank_transaction_id);
-- 4) Sprzedaż ogłoszenia tylko raz - sprawdź duplikaty przed dodaniem UNIQUE:
SELECT id_ogloszenia, COUNT(*) AS ile FROM Zamowienia GROUP BY id_ogloszenia HAVING COUNT(*) > 1;
-- ALTER TABLE Zamowienia ADD CONSTRAINT uq_zamowienia_ogloszenie UNIQUE (id_ogloszenia);
-- 5) Uzupełnij portfele istniejących użytkowników:
INSERT INTO Portfele (id_uzytkownika, saldo)
SELECT u.id_uzytkownika, 0.00 FROM Uzytkownicy u
LEFT JOIN Portfele p ON p.id_uzytkownika = u.id_uzytkownika
WHERE p.id_portfela IS NULL;
