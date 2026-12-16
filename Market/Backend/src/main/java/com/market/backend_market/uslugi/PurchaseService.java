
package com.market.backend_market.uslugi;

import com.market.backend_market.magazynPortfeli.Wallet_Repo;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.sql.Statement;
import java.util.List;

@Service
public class PurchaseService {

    private final JdbcTemplate jdbc;
    private final Wallet_Repo wallets;

    public PurchaseService(
            JdbcTemplate jdbc,
            Wallet_Repo wallets
    ) {
        this.jdbc = jdbc;
        this.wallets = wallets;
    }

    public record PurchaseResponse(
            long orderId,
            long transactionId,
            long offerId,
            BigDecimal amount
    ) {}

    private record OfferRow(
            long id,
            long sellerId,
            BigDecimal price
    ) {}

    @Transactional
    public PurchaseResponse purchase(
            long offerId,
            Authentication authentication
    ) {

        // 1. Walidacja ID ogłoszenia
        if (offerId <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Nieprawidłowe ID ogłoszenia"
            );
        }

        // 2. Ustalenie kupującego z sesji
        long buyerId = wallets.currentUserId(
                authentication.getName()
        );

        // 3. Zablokowanie ogłoszenia na czas zakupu
        List<OfferRow> offers = jdbc.query(
                """
                SELECT
                    id_ogloszenia,
                    id_uzytkownika,
                    cena
                FROM Ogloszenia
                WHERE id_ogloszenia = ?
                FOR UPDATE
                """,
                (rs, row) -> new OfferRow(
                        rs.getLong("id_ogloszenia"),
                        rs.getLong("id_uzytkownika"),
                        rs.getBigDecimal("cena")
                ),
                offerId
        );

        if (offers.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Ogłoszenie nie istnieje"
            );
        }

        OfferRow offer = offers.getFirst();

        // 4. Nie można kupić własnego ogłoszenia
        if (offer.sellerId() == buyerId) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Nie można kupić własnego ogłoszenia"
            );
        }

        // 5. Cena musi być dodatnia
        if (offer.price() == null
                || offer.price().signum() <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Nieprawidłowa cena ogłoszenia"
            );
        }

        // 6. Sprawdzenie, czy ogłoszenie już sprzedano
        Integer existing = jdbc.queryForObject(
                """
                SELECT COUNT(*)
                FROM Zamowienia
                WHERE id_ogloszenia = ?
                """,
                Integer.class,
                offerId
        );

        if (existing != null && existing > 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ogłoszenie zostało już sprzedane"
            );
        }

        // 7. Pobranie portfeli
        Wallet_Repo.WalletView buyer =
                wallets.findByUserId(buyerId)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.CONFLICT,
                                        "Brak portfela kupującego"
                                )
                        );

        Wallet_Repo.WalletView seller =
                wallets.findByUserId(offer.sellerId())
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.CONFLICT,
                                        "Brak portfela sprzedającego"
                                )
                        );

        // 8. Blokujemy oba portfele
        // Uporządkowanie zmniejsza ryzyko deadlocków
        long first = Math.min(
                buyer.walletId(),
                seller.walletId()
        );

        long second = Math.max(
                buyer.walletId(),
                seller.walletId()
        );

        List<Long> locked = jdbc.query(
                """
                SELECT id_portfela
                FROM Portfele
                WHERE id_portfela IN (?, ?)
                ORDER BY id_portfela
                FOR UPDATE
                """,
                (rs, row) -> rs.getLong("id_portfela"),
                first,
                second
        );

        if (locked.size() != 2) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Nie znaleziono obu portfeli"
            );
        }

        // 9. Pobranie środków kupującego
        int debited = jdbc.update(
                """
                UPDATE Portfele
                SET saldo = saldo - ?
                WHERE id_portfela = ?
                  AND saldo >= ?
                """,
                offer.price(),
                buyer.walletId(),
                offer.price()
        );

        if (debited != 1) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Niewystarczające środki"
            );
        }

        // 10. Dodanie pieniędzy sprzedającemu
        int credited = jdbc.update(
                """
                UPDATE Portfele
                SET saldo = saldo + ?
                WHERE id_portfela = ?
                """,
                offer.price(),
                seller.walletId()
        );

        if (credited != 1) {
            throw new IllegalStateException(
                    "Nie udało się uznać portfela sprzedawcy"
            );
        }

        // 11. Zapis transakcji portfelowej
        KeyHolder transactionKey =
                new GeneratedKeyHolder();

        int transactionRows = jdbc.update(
                connection -> {
                    var ps = connection.prepareStatement(
                            """
                            INSERT INTO Transakcje_Portfelowe
                            (
                                id_nadawcy,
                                id_odbiorcy,
                                kwota,
                                status,
                                data
                            )
                            VALUES (?, ?, ?, 'COMPLETED', NOW())
                            """,
                            Statement.RETURN_GENERATED_KEYS
                    );

                    ps.setLong(1, buyer.walletId());
                    ps.setLong(2, seller.walletId());
                    ps.setBigDecimal(3, offer.price());

                    return ps;
                },
                transactionKey
        );

        if (transactionRows != 1
                || transactionKey.getKey() == null) {

            throw new IllegalStateException(
                    "Nie zapisano transakcji portfelowej"
            );
        }

        long transactionId =
                transactionKey.getKey().longValue();

        // 12. Zapis zamówienia
        KeyHolder orderKey = new GeneratedKeyHolder();

        int orderRows = jdbc.update(
                connection -> {
                    var ps = connection.prepareStatement(
                            """
                            INSERT INTO Zamowienia
                            (
                                id_transakcji,
                                id_ogloszenia
                            )
                            VALUES (?, ?)
                            """,
                            Statement.RETURN_GENERATED_KEYS
                    );

                    ps.setLong(1, transactionId);
                    ps.setLong(2, offerId);

                    return ps;
                },
                orderKey
        );

        if (orderRows != 1
                || orderKey.getKey() == null) {

            throw new IllegalStateException(
                    "Nie zapisano zamówienia"
            );
        }

        // 13. Zwrócenie potwierdzenia zakupu
        return new PurchaseResponse(
                orderKey.getKey().longValue(),
                transactionId,
                offerId,
                offer.price()
        );
    }
}
