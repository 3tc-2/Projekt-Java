
package com.market.backend_market.magazynOfert;

import com.market.backend_market.magazynKlientow.User_Repo;
import com.market.backend_market.models.Offer;
import com.market.backend_market.models.User;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class Offer_Repo {

    private final JdbcTemplate jdbcTemplate;
    private final User_Repo userRepo;

    public Offer_Repo(
            JdbcTemplate jdbcTemplate,
            User_Repo userRepo
    ) {
        this.jdbcTemplate = jdbcTemplate;
        this.userRepo = userRepo;
    }

    // ID aktualnie zalogowanego użytkownika
    public Long getCurrentUserId(
            Authentication authentication
    ) {
        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(
                authentication.getPrincipal()
        )) {
            throw new IllegalStateException(
                    "Użytkownik nie jest zalogowany"
            );
        }

        String login = authentication.getName();

        return userRepo.findByLogin(login)
                .map(User::getId)
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Nie znaleziono użytkownika: "
                                        + login
                        )
                );
    }

    // Sortowanie wyników
    private String resolveOrderBy(
            String sortBy,
            String direction
    ) {
        String column = switch (
                sortBy == null
                        ? ""
                        : sortBy.toLowerCase()
                ) {
            case "cena", "price" -> "cena";
            case "tytul", "title" -> "tytul";
            case "kategoria", "category" -> "kategoria";
            default -> "id_ogloszenia";
        };

        String dir = "desc".equalsIgnoreCase(direction)
                ? "DESC"
                : "ASC";

        return column + " " + dir;
    }

    // ========================================
    // WYSZUKIWANIE PO ID
    // ========================================

    // Szczegóły również sprzedanego ogłoszenia
    public Optional<Offer> findById(Long id) {

        String sql = """
                SELECT *
                FROM ogloszenia
                WHERE id_ogloszenia = ?
                """;

        return jdbcTemplate.query(
                sql,
                new Offer_Row_Mapper(),
                id
        ).stream().findFirst();
    }

    // ========================================
    // AKTYWNE OGŁOSZENIA PO NAZWIE
    // ========================================

    public List<Offer> findByTitle(String title) {

        return jdbcTemplate.query(
                """
                SELECT o.*
                FROM ogloszenia o
                WHERE o.tytul LIKE ?
                  AND NOT EXISTS (
                      SELECT 1
                      FROM zamowienia z
                      WHERE z.id_ogloszenia =
                            o.id_ogloszenia
                  )
                """,
                new Offer_Row_Mapper(),
                "%" + title + "%"
        );
    }

    // ========================================
    // AKTYWNE OGŁOSZENIA PO KATEGORII
    // ========================================

    public List<Offer> findByCategory(
            String category
    ) {

        return jdbcTemplate.query(
                """
                SELECT o.*
                FROM ogloszenia o
                WHERE o.kategoria = ?
                  AND NOT EXISTS (
                      SELECT 1
                      FROM zamowienia z
                      WHERE z.id_ogloszenia =
                            o.id_ogloszenia
                  )
                """,
                new Offer_Row_Mapper(),
                category
        );
    }

    // ========================================
    // AKTYWNE OGŁOSZENIA UŻYTKOWNIKA
    // ========================================

    public List<Offer> findByUserId(int userId) {

        return jdbcTemplate.query(
                """
                SELECT o.*
                FROM ogloszenia o
                WHERE o.id_uzytkownika = ?
                  AND NOT EXISTS (
                      SELECT 1
                      FROM zamowienia z
                      WHERE z.id_ogloszenia =
                            o.id_ogloszenia
                  )
                """,
                new Offer_Row_Mapper(),
                userId
        );
    }

    // ========================================
    // MODEL ARCHIWALNEGO OGŁOSZENIA
    // ========================================

    public record ArchivedOffer(
            Offer offer,
            long orderId,
            long transactionId,
            BigDecimal amount,
            LocalDateTime purchasedAt
    ) {}

    private final org.springframework.jdbc.core
            .RowMapper<ArchivedOffer> archiveMapper =
            (rs, row) -> new ArchivedOffer(
                    new Offer_Row_Mapper()
                            .mapRow(rs, row),

                    rs.getLong("id_zamowienia"),
                    rs.getLong("id_transakcji"),
                    rs.getBigDecimal("kwota"),
                    rs.getTimestamp("data")
                            .toLocalDateTime()
            );

    // ========================================
    // ARCHIWUM SPRZEDAJĄCEGO
    // ========================================

    public List<ArchivedOffer> soldArchive(
            Authentication authentication
    ) {

        long userId = getCurrentUserId(authentication);

        return jdbcTemplate.query(
                """
                SELECT
                    o.*,
                    z.id_zamowienia,
                    t.id_transakcji,
                    t.kwota,
                    t.data
                FROM ogloszenia o
                JOIN zamowienia z
                    ON z.id_ogloszenia =
                       o.id_ogloszenia
                JOIN transakcje_portfelowe t
                    ON t.id_transakcji =
                       z.id_transakcji
                WHERE o.id_uzytkownika = ?
                ORDER BY
                    t.data DESC,
                    z.id_zamowienia DESC
                """,
                archiveMapper,
                userId
        );
    }

    // ========================================
    // ARCHIWUM KUPUJĄCEGO
    // ========================================

    public List<ArchivedOffer> boughtArchive(
            Authentication authentication
    ) {

        long userId = getCurrentUserId(authentication);

        return jdbcTemplate.query(
                """
                SELECT
                    o.*,
                    z.id_zamowienia,
                    t.id_transakcji,
                    t.kwota,
                    t.data
                FROM zamowienia z
                JOIN ogloszenia o
                    ON o.id_ogloszenia =
                       z.id_ogloszenia
                JOIN transakcje_portfelowe t
                    ON t.id_transakcji =
                       z.id_transakcji
                JOIN portfele buyer
                    ON buyer.id_portfela =
                       t.id_nadawcy
                WHERE buyer.id_uzytkownika = ?
                ORDER BY
                    t.data DESC,
                    z.id_zamowienia DESC
                """,
                archiveMapper,
                userId
        );
    }

    // ========================================
    // ZDJĘCIE OGŁOSZENIA
    // ========================================

    public boolean setOfferImage(
            int offer_id,
            String adres_zdjecia
    ) {

        String sql = """
                UPDATE ogloszenia
                SET adres_zdjecia = ?
                WHERE id_ogloszenia = ?
                """;

        int rows = jdbcTemplate.update(
                connection -> {
                    PreparedStatement ps =
                            connection.prepareStatement(sql);

                    ps.setString(1, adres_zdjecia);
                    ps.setInt(2, offer_id);

                    return ps;
                }
        );

        return rows > 0;
    }

    // ========================================
    // DODAWANIE NOWEGO OGŁOSZENIA
    // ========================================

    public boolean newOffer(
            Offer offer,
            Authentication authentication
    ) {

        long currentUserId =
                getCurrentUserId(authentication);

        String sql = """
                INSERT INTO ogloszenia
                (
                    tytul,
                    opis,
                    kategoria,
                    cena,
                    id_uzytkownika
                )
                VALUES (?, ?, ?, ?, ?)
                """;

        KeyHolder keyHolder =
                new GeneratedKeyHolder();

        jdbcTemplate.update(
                connection -> {

                    PreparedStatement ps =
                            connection.prepareStatement(
                                    sql,
                                    Statement.RETURN_GENERATED_KEYS
                            );

                    ps.setString(1, offer.getTitle());
                    ps.setString(2, offer.getDescription());
                    ps.setString(3, offer.getKategory());
                    ps.setDouble(4, offer.getPrice());
                    ps.setLong(5, currentUserId);

                    return ps;
                },
                keyHolder
        );

        return keyHolder.getKey() != null;
    }

    // ========================================
    // EDYCJA OGŁOSZENIA
    // ========================================

    // Nie można edytować sprzedanego ogłoszenia
    public boolean editOffer(
            Offer offer,
            Authentication authentication
    ) {

        Long currentUserId =
                getCurrentUserId(authentication);

        String sql = """
                UPDATE ogloszenia
                SET
                    tytul = ?,
                    opis = ?,
                    kategoria = ?,
                    cena = ?
                WHERE id_ogloszenia = ?
                  AND id_uzytkownika = ?
                  AND NOT EXISTS (
                      SELECT 1
                      FROM zamowienia z
                      WHERE z.id_ogloszenia =
                            ogloszenia.id_ogloszenia
                  )
                """;

        int rows = jdbcTemplate.update(
                connection -> {

                    PreparedStatement ps =
                            connection.prepareStatement(sql);

                    ps.setString(1, offer.getTitle());
                    ps.setString(2, offer.getDescription());
                    ps.setString(3, offer.getKategory());
                    ps.setDouble(4, offer.getPrice());
                    ps.setLong(5, offer.getId());
                    ps.setLong(6, currentUserId);

                    return ps;
                }
        );

        return rows > 0;
    }

    // ========================================
    // USUWANIE OGŁOSZENIA
    // ========================================

    // Sprzedanego ogłoszenia nie usuwamy
    public boolean deleteOffer(
            Long id,
            Authentication authentication
    ) {

        Long currentUserId =
                getCurrentUserId(authentication);

        String sql = """
                DELETE FROM ogloszenia
                WHERE id_ogloszenia = ?
                  AND id_uzytkownika = ?
                  AND NOT EXISTS (
                      SELECT 1
                      FROM zamowienia z
                      WHERE z.id_ogloszenia =
                            ogloszenia.id_ogloszenia
                  )
                """;

        int rows = jdbcTemplate.update(
                connection -> {

                    PreparedStatement ps =
                            connection.prepareStatement(sql);

                    ps.setLong(1, id);
                    ps.setLong(2, currentUserId);

                    return ps;
                }
        );

        return rows > 0;
    }

    // ========================================
    // WYSZUKIWARKA OGŁOSZEŃ
    // ========================================

    // Pokazuje wyłącznie niesprzedane oferty
    public List<Offer> searchOffers(
            String query,
            String category,
            Double minPrice,
            Double maxPrice,
            Long userId,
            String sortBy,
            String direction,
            int page,
            int size
    ) {

        int safePage = Math.max(page, 0);

        int safeSize = Math.min(
                Math.max(size, 1),
                100
        );

        int offset = safePage * safeSize;

        StringBuilder sql = new StringBuilder(
                """
                SELECT o.*
                FROM ogloszenia o
                WHERE NOT EXISTS (
                    SELECT 1
                    FROM zamowienia z
                    WHERE z.id_ogloszenia =
                          o.id_ogloszenia
                )
                """
        );

        List<Object> params = new ArrayList<>();

        // Szukanie po nazwie i opisie
        if (query != null && !query.isBlank()) {

            String pattern =
                    "%" + query.trim() + "%";

            sql.append(
                    """
                     AND (
                         LOWER(o.tytul) LIKE LOWER(?)
                         OR LOWER(o.opis) LIKE LOWER(?)
                     )
                    """
            );

            params.add(pattern);
            params.add(pattern);
        }

        // Kategoria
        if (category != null && !category.isBlank()) {

            sql.append(" AND o.kategoria = ?");
            params.add(category.trim());
        }

        // Minimalna cena
        if (minPrice != null) {

            sql.append(" AND o.cena >= ?");
            params.add(minPrice);
        }

        // Maksymalna cena
        if (maxPrice != null) {

            sql.append(" AND o.cena <= ?");
            params.add(maxPrice);
        }

        // ID właściciela
        if (userId != null) {

            sql.append(" AND o.id_uzytkownika = ?");
            params.add(userId);
        }

        // Sortowanie
        sql.append(" ORDER BY ")
                .append(resolveOrderBy(
                        sortBy,
                        direction
                ));

        // Stronicowanie
        sql.append(" LIMIT ? OFFSET ?");

        params.add(safeSize);
        params.add(offset);

        return jdbcTemplate.query(
                sql.toString(),
                new Offer_Row_Mapper(),
                params.toArray()
        );
    }
}
