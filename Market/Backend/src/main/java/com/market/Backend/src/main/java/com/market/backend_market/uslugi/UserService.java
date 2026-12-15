
package com.market.backend_market.uslugi;

import com.market.backend_market.magazynKlientow.User_Repo;
import com.market.backend_market.models.User;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
public class UserService {

    private final User_Repo userRepo;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbcTemplate;

    public UserService(
            User_Repo userRepo,
            PasswordEncoder passwordEncoder,
            JdbcTemplate jdbcTemplate
    ) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
        this.jdbcTemplate = jdbcTemplate;
    }

    // ========================================
    // REJESTRACJA UŻYTKOWNIKA
    // ========================================

    @Transactional
    public Long register(
            String imie,
            String nazwisko,
            String login,
            String haslo,
            String email
    ) {

        // 1. Sprawdzenie wymaganych danych
        if (imie == null || imie.isBlank()
                || nazwisko == null || nazwisko.isBlank()
                || login == null || login.isBlank()
                || email == null || email.isBlank()) {

            throw new IllegalArgumentException(
                    "Wszystkie pola są wymagane"
            );
        }

        // 2. Usunięcie zbędnych spacji
        imie = imie.trim();
        nazwisko = nazwisko.trim();
        login = login.trim();
        email = email.trim().toLowerCase(Locale.ROOT);

        // 3. Sprawdzenie długości pól w bazie
        if (imie.length() > 30
                || nazwisko.length() > 30
                || login.length() > 50
                || email.length() > 50) {

            throw new IllegalArgumentException(
                    "Przekroczono dopuszczalną długość danych"
            );
        }

        // 4. Walidacja hasła
        validatePassword(haslo);

        // 5. Sprawdzenie loginu
        if (userRepo.existsByLogin(login)) {
            throw new IllegalArgumentException(
                    "Podany login jest już zajęty"
            );
        }

        // 6. Sprawdzenie adresu email
        if (userRepo.existsByEmail(email)) {
            throw new IllegalArgumentException(
                    "Podany adres email jest już zajęty"
            );
        }

        // 7. Przygotowanie użytkownika
        User user = new User();

        user.setImie(imie);
        user.setNazwisko(nazwisko);
        user.setLogin(login);
        user.setMail(email);

        // Nigdy nie zapisujemy hasła jawnym tekstem
        user.setHaslo(
                passwordEncoder.encode(haslo)
        );

        // 8. Zapis użytkownika w bazie
        Long userId = userRepo.save(user);

        if (userId == null || userId <= 0) {
            throw new IllegalStateException(
                    "Nie udało się utworzyć użytkownika"
            );
        }

        // 9. Automatyczne utworzenie portfela
        int createdWallet = jdbcTemplate.update(
                """
                INSERT INTO Portfele (
                    id_uzytkownika,
                    saldo
                )
                VALUES (?, 0.00)
                """,
                userId
        );

        if (createdWallet != 1) {
            throw new IllegalStateException(
                    "Nie udało się utworzyć portfela"
            );
        }

        // 10. Użytkownik i portfel są utworzeni
        return userId;
    }

    // ========================================
    // ZMIANA HASŁA
    // ========================================

    @Transactional
    public void changePassword(
            String login,
            String oldPassword,
            String newPassword
    ) {

        // 1. Walidacja loginu
        if (login == null || login.isBlank()) {
            throw new IllegalArgumentException(
                    "Nie znaleziono zalogowanego użytkownika"
            );
        }

        // 2. Walidacja starego hasła
        if (oldPassword == null
                || oldPassword.isBlank()) {

            throw new IllegalArgumentException(
                    "Podaj obecne hasło"
            );
        }

        // 3. Walidacja nowego hasła
        validatePassword(newPassword);

        // 4. Pobranie użytkownika
        User user = userRepo.findByLogin(login)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Nie znaleziono użytkownika"
                        )
                );

        // 5. Sprawdzenie obecnego hasła
        if (!passwordEncoder.matches(
                oldPassword,
                user.getHaslo()
        )) {

            throw new IllegalArgumentException(
                    "Obecne hasło jest nieprawidłowe"
            );
        }

        // 6. Blokada ustawienia identycznego hasła
        if (passwordEncoder.matches(
                newPassword,
                user.getHaslo()
        )) {

            throw new IllegalArgumentException(
                    "Nowe hasło musi różnić się od obecnego"
            );
        }

        // 7. Hashowanie nowego hasła
        String newPasswordHash =
                passwordEncoder.encode(newPassword);

        // 8. Zmiana hasła + unieważnienie sesji
        int updated = jdbcTemplate.update(
                """
                UPDATE Uzytkownicy
                SET
                    haslo = ?,
                    session_version = session_version + 1
                WHERE id_uzytkownika = ?
                  AND haslo = ?
                """,
                newPasswordHash,
                user.getId(),
                user.getHaslo()
        );

        if (updated != 1) {
            throw new IllegalStateException(
                    "Nie udało się zmienić hasła. "
                            + "Spróbuj ponownie."
            );
        }
    }

    // ========================================
    // WALIDACJA HASŁA
    // ========================================

    private void validatePassword(String password) {

        if (password == null
                || password.length() < 8) {

            throw new IllegalArgumentException(
                    "Hasło musi mieć minimum 8 znaków"
            );
        }

        // Ograniczenie dla BCrypt
        int passwordBytes = password
                .getBytes(StandardCharsets.UTF_8)
                .length;

        if (passwordBytes > 72) {
            throw new IllegalArgumentException(
                    "Hasło może mieć maksymalnie "
                            + "72 bajty UTF-8"
            );
        }
    }
}
