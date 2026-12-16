
package com.market.backend_market.controllers;

import com.market.backend_market.magazynPortfeli.Wallet_Repo;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/wallet")
public class Wallet_Controller {

    private final Wallet_Repo wallets;

    public Wallet_Controller(Wallet_Repo wallets) {
        this.wallets = wallets;
    }

    // Saldo zalogowanego użytkownika
    @GetMapping("/me")
    public Wallet_Repo.WalletView me(
            Authentication authentication
    ) {

        long userId = wallets.currentUserId(
                authentication.getName()
        );

        return wallets.findByUserId(userId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Portfel nie istnieje"
                        )
                );
    }

    // Historia transakcji między portfelami
    @GetMapping("/transactions")
    public List<Wallet_Repo.TransferView> transactions(
            Authentication authentication
    ) {

        var wallet = me(authentication);

        return wallets.transfers(wallet.walletId());
    }

    // Historia przelewów bankowych i testowych
    @GetMapping("/bank-transactions")
    public List<Wallet_Repo.BankTransferView> bankTransactions(
            Authentication authentication
    ) {

        var wallet = me(authentication);

        return wallets.bankTransfers(wallet.walletId());
    }
}
