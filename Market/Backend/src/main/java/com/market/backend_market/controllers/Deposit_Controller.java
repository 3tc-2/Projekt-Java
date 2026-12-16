
package com.market.backend_market.controllers;

import com.market.backend_market.uslugi.DepositService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/deposits")
public class Deposit_Controller {

    private final DepositService deposits;

    public Deposit_Controller(
            DepositService deposits
    ) {
        this.deposits = deposits;
    }

    public record DepositRequest(BigDecimal amount) {}

    @PostMapping
    public ResponseEntity<DepositService.DepositView> create(
            @RequestBody DepositRequest request,
            Authentication authentication
    ) {

        if (request == null || request.amount() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Podaj amount"
            );
        }

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        deposits.create(
                                request.amount(),
                                authentication
                        )
                );
    }

    @GetMapping("/{id}")
    public DepositService.DepositView status(
            @PathVariable long id,
            Authentication authentication
    ) {
        return deposits.status(id, authentication);
    }
}
