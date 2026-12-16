-- WYŁĄCZNIE LOKALNA BAZA TESTOWA. Nie wykonuj w produkcji.
-- Brak endpointu publicznego pozwalajacego zwiekszac saldo.
-- Jedno wywolanie daje JEDNA testowa wplate. Powtorne wywolanie = kolejna wplata.
USE Market_Baza;

DELIMITER //
DROP PROCEDURE IF EXISTS DEV_doladuj_portfel //
CREATE PROCEDURE DEV_doladuj_portfel(IN p_login VARCHAR(50), IN p_kwota DECIMAL(10,2))
BEGIN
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
    FROM Portfele p JOIN Uzytkownicy u ON u.id_uzytkownika=p.id_uzytkownika
    WHERE u.login=p_login LIMIT 1 FOR UPDATE;

    IF v_portfel IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Nie znaleziono portfela dla loginu';
    END IF;

    UPDATE Portfele SET saldo=saldo+p_kwota WHERE id_portfela=v_portfel;
    IF ROW_COUNT() <> 1 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Nie zapisano salda';
    END IF;

    INSERT INTO Transakcje_Bankowe(id_portfela,nr_konta,typ,kwota,status,data)
    VALUES(v_portfel,NULL,'TEST_CREDIT',p_kwota,'COMPLETED',NOW());

    COMMIT;
END //
DELIMITER ;

-- Uzycie (zmien login na istniejace konto):
-- CALL DEV_doladuj_portfel('jan123', 200.00);
-- SELECT u.login, p.saldo FROM Uzytkownicy u JOIN Portfele p USING(id_uzytkownika);

-- USUN PROCEDURE PRZED PUBLIKACJA BAZY:
-- DROP PROCEDURE IF EXISTS DEV_doladuj_portfel;
