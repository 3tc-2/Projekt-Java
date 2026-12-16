
package com.market.backend_market.magazynPortfeli;

import com.market.backend_market.magazynKlientow.User_Repo;
import com.market.backend_market.models.User;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class Wallet_Repo {

    private final JdbcTemplate jdbc;
    private final User_Repo users;

    public Wallet_Repo(
            JdbcTemplate jdbc,
            User_Repo users
    ) {
        this.jdbc = jdbc;
        this.users = users;
    }

    // ID użytkownika na podstawie loginu z sesji
    public long currentUserId(String login) {
        return users.findByLogin(login)
                .map(User::getId)
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Nie znaleziono użytkownika"
                        )
                );
    }

    // Pobranie portfela
    public Optional<WalletView> findByUserId(long userId) {

        String sql = """
            SELECT id_portfela, id_uzytkownika, saldo
            FROM Portfele
            WHERE id_uzytkownika = ?
            """;

        return jdbc.query(
                sql,
                (rs, row) -> new WalletView(
                        rs.getLong("id_portfela"),
                        rs.getLong("id_uzytkownika"),
                        rs.getBigDecimal("saldo")
                ),
                userId
        ).stream().findFirst();
    }

    // Historia przelewów między portfelami
    public List<TransferView> transfers(long walletId) {

        String sql = """
            SELECT
                id_transakcji,
                id_nadawcy,
                id_odbiorcy,
                kwota,
                status,
                data
            FROM Transakcje_Portfelowe
            WHERE id_nadawcy = ?
               OR id_odbiorcy = ?
            ORDER BY data DESC, id_transakcji DESC
            LIMIT 100
            """;

        return jdbc.query(
                sql,
                (rs, row) -> new TransferView(
                        rs.getLong("id_transakcji"),
                        rs.getLong("id_nadawcy"),
                        rs.getLong("id_odbiorcy"),
                        rs.getBigDecimal("kwota"),
                        rs.getString("status"),
                        rs.getTimestamp("data").toLocalDateTime()
                ),
                walletId,
                walletId
        );
    }

    // Historia wpłat bankowych i testowych
    public List<BankTransferView> bankTransfers(
            long walletId
    ) {

        String sql = """
            SELECT
                id_transakcji,
                kwota,
                typ,
                status,
                data
            FROM Transakcje_Bankowe
            WHERE id_portfela = ?
            ORDER BY data DESC, id_transakcji DESC
            LIMIT 100
            """;

        return jdbc.query(
                sql,
                (rs, row) -> new BankTransferView(
                        rs.getLong("id_transakcji"),
                        rs.getBigDecimal("kwota"),
                        rs.getString("typ"),
                        rs.getString("status"),
                        rs.getTimestamp("data").toLocalDateTime()
                ),
                walletId
        );
    }

    public record WalletView(
            long walletId,
            long userId,
            BigDecimal balance
    ) {}

    public record TransferView(
            long transactionId,
            long senderWalletId,
            long receiverWalletId,
            BigDecimal amount,
            String status,
            LocalDateTime date
    ) {}

    public record BankTransferView(
            long transactionId,
            BigDecimal amount,
            String type,
            String status,
            LocalDateTime date
    ) {}
}
