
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

@Service
public class DepositService {

    private final JdbcTemplate jdbc;
    private final Wallet_Repo wallets;

    public DepositService(
            JdbcTemplate jdbc,
            Wallet_Repo wallets
    ) {
        this.jdbc = jdbc;
        this.wallets = wallets;
    }

    public record DepositView(
            long depositId,
            BigDecimal amount,
            String status,
            String transferTitle
    ) {}

    // Utworzenie zlecenia wpłaty
    @Transactional
    public DepositView create(
            BigDecimal amount,
            Authentication authentication
    ) {

        if (amount == null
                || amount.scale() > 2
                || amount.signum() <= 0
                || amount.compareTo(
                new BigDecimal("99999999.99")
        ) > 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Podaj poprawną kwotę"
            );
        }

        long userId = wallets.currentUserId(
                authentication.getName()
        );

        Wallet_Repo.WalletView wallet =
                wallets.findByUserId(userId)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.CONFLICT,
                                        "Brak portfela"
                                )
                        );

        KeyHolder key = new GeneratedKeyHolder();

        int inserted = jdbc.update(
                connection -> {
                    var ps = connection.prepareStatement(
                            """
                            INSERT INTO Transakcje_Bankowe
                            (
                                id_portfela,
                                nr_konta,
                                typ,
                                kwota,
                                status,
                                data
                            )
                            VALUES (?, NULL, 'WPLATA',
                                    ?, 'PENDING', NOW())
                            """,
                            Statement.RETURN_GENERATED_KEYS
                    );

                    ps.setLong(1, wallet.walletId());
                    ps.setBigDecimal(2, amount);

                    return ps;
                },
                key
        );

        if (inserted != 1 || key.getKey() == null) {
            throw new IllegalStateException(
                    "Nie zapisano wpłaty"
            );
        }

        long depositId = key.getKey().longValue();

        return new DepositView(
                depositId,
                amount,
                "PENDING",
                "MARKET-" + depositId
        );
    }

    // Status wpłaty
    public DepositView status(
            long depositId,
            Authentication authentication
    ) {

        long userId = wallets.currentUserId(
                authentication.getName()
        );

        Wallet_Repo.WalletView wallet =
                wallets.findByUserId(userId)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Brak portfela"
                                )
                        );

        return jdbc.query(
                        """
                        SELECT
                            id_transakcji,
                            kwota,
                            status
                        FROM Transakcje_Bankowe
                        WHERE id_transakcji = ?
                          AND id_portfela = ?
                          AND typ = 'WPLATA'
                        """,
                        (rs, row) -> new DepositView(
                                rs.getLong("id_transakcji"),
                                rs.getBigDecimal("kwota"),
                                rs.getString("status"),
                                "MARKET-" + rs.getLong("id_transakcji")
                        ),
                        depositId,
                        wallet.walletId()
                ).stream().findFirst()
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Nie znaleziono wpłaty"
                        )
                );
    }
}
