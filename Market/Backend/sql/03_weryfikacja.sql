USE Market_Baza;
SELECT u.login, p.id_portfela, p.saldo FROM Uzytkownicy u LEFT JOIN Portfele p ON u.id_uzytkownika=p.id_uzytkownika ORDER BY u.id_uzytkownika;
SELECT * FROM Transakcje_Bankowe ORDER BY id_transakcji DESC LIMIT 20;
SELECT * FROM Transakcje_Portfelowe ORDER BY id_transakcji DESC LIMIT 20;
SELECT * FROM Zamowienia ORDER BY id_zamowienia DESC LIMIT 20;
