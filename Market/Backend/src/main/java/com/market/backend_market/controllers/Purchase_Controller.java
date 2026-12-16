
package com.market.backend_market.controllers;

import com.market.backend_market.uslugi.PurchaseService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/payments")
public class Purchase_Controller {

    private final PurchaseService purchases;

    public Purchase_Controller(
            PurchaseService purchases
    ) {
        this.purchases = purchases;
    }

    public record PurchaseRequest(Long offerId) {}

    @PostMapping("/purchase")
    public ResponseEntity<PurchaseService.PurchaseResponse> purchase(
            @RequestBody PurchaseRequest request,
            Authentication authentication
    ) {

        if (request == null || request.offerId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Podaj offerId"
            );
        }

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        purchases.purchase(
                                request.offerId(),
                                authentication
                        )
                );
    }
}
