
package com.market.backend_market.uslugi;

import com.market.backend_market.magazynKlientow.User_Repo;
import com.market.backend_market.models.User;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.regex.Pattern;

@Service
public class UserService {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    private static final Pattern LOGIN_PATTERN = Pattern.compile(
            "^[a-zA-Z0-9._-]+$"
    );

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

    @Transactional
    public Long register(
            String imie,
            String nazwisko,
            String login,
            String haslo,
            String email
    ) {

        // 1. Sprawdzanie wymaganych pól
        if (imie == null || imie.isBlank()
                || nazwisko == null || nazwisko.isBlank()
                || login == null || login.isBlank()
                || email == null || email.isBlank()
                || haslo == null || haslo.isBlank()) {

            throw new IllegalArgumentException(
                    "Wszystkie pola są wymagane"
            );
        }

        // 2. Usuwanie zbędnych spacji
        imie = imie.trim();
        nazwisko = nazwisko.trim();
        login = login.trim();
        email = email.trim().toLowerCase(Locale.ROOT);

        // 3. Sprawdzanie długości
        if (imie.length() > 30) {
            throw new IllegalArgumentException(
                    "Imię może mieć maksymalnie 30 znaków"
            );
        }

        if (nazwisko.length() > 30) {
            throw new IllegalArgumentException(
                    "Nazwisko może mieć maksymalnie 30 znaków"
            );
        }

        if (login.length() < 3 || login.length() > 50) {
            throw new IllegalArgumentException(
                    "Login musi mieć od 3 do 50 znaków"
            );
        }

        if (email.length() > 50) {
            throw new IllegalArgumentException(
                    "Adres e-mail może mieć maksymalnie 50 znaków"
            );
        }

        // 4. Sprawdzanie loginu
        if (!LOGIN_PATTERN.matcher(login).matches()) {
            throw new IllegalArgumentException(
                    "Login może zawierać tylko litery, cyfry, kropki, myślniki i podkreślenia"
            );
        }

        // 5. Sprawdzanie adresu e-mail
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new IllegalArgumentException(
                    "Nieprawidłowy adres e-mail"
            );
        }

        // 6. Sprawdzanie hasła
        int hasloBytes = haslo.getBytes(
                StandardCharsets.UTF_8
        ).length;

        if (haslo.length() < 8 || hasloBytes > 72) {
            throw new IllegalArgumentException(
                    "Hasło musi mieć minimum 8 znaków i maksymalnie 72 bajty UTF-8"
            );
        }

        // 7. Sprawdzanie unikalności
        if (userRepo.existsByLogin(login)) {
            throw new IllegalArgumentException(
                    "Podany login jest już zajęty"
            );
        }

        if (userRepo.existsByEmail(email)) {
            throw new IllegalArgumentException(
                    "Podany adres e-mail jest już zajęty"
            );
        }

        // 8. Tworzenie użytkownika
        User user = new User();

        user.setImie(imie);
        user.setNazwisko(nazwisko);
        user.setLogin(login);
        user.setMail(email);

        // 9. Hashowanie hasła BCrypt
        user.setHaslo(passwordEncoder.encode(haslo));

        // 10. Zapis do bazy danych
        Long userId = userRepo.save(user);
        if (userId == null || userId <= 0) {
            throw new IllegalStateException("Nie udało się utworzyć użytkownika");
        }
        int created = jdbcTemplate.update("""
                INSERT INTO Portfele (id_uzytkownika, saldo)
                VALUES (?, 0.00)
                """, userId);
        if (created != 1) {
            throw new IllegalStateException("Nie udało się utworzyć portfela");
        }
        return userId;
    }

    @Transactional
    public void changePassword(
            String login,
            String oldPassword,
            String newPassword
    ) {

        // 1. Walidacja pól
        if (oldPassword == null || oldPassword.isBlank()
                || newPassword == null || newPassword.isBlank()) {

            throw new IllegalArgumentException(
                    "Obecne i nowe hasło są wymagane"
            );
        }

        // 2. Walidacja nowego hasła
        int passwordBytes = newPassword
                .getBytes(StandardCharsets.UTF_8)
                .length;

        if (newPassword.length() < 8 || passwordBytes > 72) {
            throw new IllegalArgumentException(
                    "Nowe hasło musi mieć minimum 8 znaków " +
                            "i maksymalnie 72 bajty UTF-8"
            );
        }

        // 3. Pobieranie użytkownika z bazy
        User user = userRepo.findByLogin(login)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Nie znaleziono użytkownika"
                        )
                );

        // 4. Sprawdzanie obecnego hasła
        if (!passwordEncoder.matches(
                oldPassword,
                user.getHaslo()
        )) {
            throw new IllegalArgumentException(
                    "Nieprawidłowe obecne hasło"
            );
        }

        // 5. Sprawdzanie czy hasło się zmienia
        if (passwordEncoder.matches(
                newPassword,
                user.getHaslo()
        )) {
            throw new IllegalArgumentException(
                    "Nowe hasło musi być inne niż obecne"
            );
        }

        // 6. Hashowanie nowego hasła
        String newPasswordHash =
                passwordEncoder.encode(newPassword);

        // 7. Aktualizacja hasła w MySQL
        int updated = jdbcTemplate.update("""
                UPDATE Uzytkownicy
                SET haslo = ?, session_version = session_version + 1
                WHERE id_uzytkownika = ? AND haslo = ?
                """, newPasswordHash, user.getId(), user.getHaslo());

        if (updated != 1) {
            throw new IllegalStateException(
                    "Nie udało się zmienić hasła"
            );
        }
    }

}
