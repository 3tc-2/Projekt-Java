
package com.market.backend_market.controllers;

import com.market.backend_market.magazynOfert.Offer_Repo;
import com.market.backend_market.models.Offer;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/offers")
public class Offers_Controller {

    private final Offer_Repo offer_Repo;

    public Offers_Controller(Offer_Repo offer_Repo) {
        this.offer_Repo = offer_Repo;
    }

    // ========================================
    // OGŁOSZENIE PO ID
    // ========================================

    // Zwraca również sprzedane ogłoszenia
    @GetMapping("/findById")
    public Offer findById(@RequestParam Long id) {

        return offer_Repo.findById(id)
                .orElse(null);
    }

    // ========================================
    // WYSZUKIWANIE PO NAZWIE
    // ========================================

    @GetMapping("/findByName")
    public List<Offer> findByName(
            @RequestParam String name
    ) {

        return offer_Repo.findByTitle(name);
    }

    // ========================================
    // WYSZUKIWANIE PO KATEGORII
    // ========================================

    @GetMapping("/findByCategory")
    public List<Offer> findByCategory(
            @RequestParam String category
    ) {

        return offer_Repo.findByCategory(category);
    }

    // ========================================
    // OFERTY UŻYTKOWNIKA
    // ========================================

    @GetMapping("/findByUserId")
    public List<Offer> findByUserId(
            @RequestParam int userId
    ) {

        return offer_Repo.findByUserId(userId);
    }

    // ========================================
    // ARCHIWUM SPRZEDANYCH OGŁOSZEŃ
    // ========================================

    @GetMapping("/archive/sold")
    public List<Offer_Repo.ArchivedOffer> soldArchive(
            Authentication authentication
    ) {

        return offer_Repo.soldArchive(authentication);
    }

    // ========================================
    // ARCHIWUM KUPIONYCH OGŁOSZEŃ
    // ========================================

    @GetMapping("/archive/bought")
    public List<Offer_Repo.ArchivedOffer> boughtArchive(
            Authentication authentication
    ) {

        return offer_Repo.boughtArchive(authentication);
    }

    // ========================================
    // DODAWANIE OGŁOSZENIA
    // ========================================

    @PostMapping("/addOffer")
    public Boolean addOffer(
            @RequestBody Offer offer,
            Authentication authentication
    ) {

        return offer_Repo.newOffer(
                offer,
                authentication
        );
    }

    // ========================================
    // EDYCJA OGŁOSZENIA
    // ========================================

    @PutMapping("/updateOffer")
    public Boolean updateOffer(
            @RequestBody Offer offer,
            Authentication authentication
    ) {

        return offer_Repo.editOffer(
                offer,
                authentication
        );
    }

    // ========================================
    // USUWANIE OGŁOSZENIA
    // ========================================

    @DeleteMapping("/deleteOffer/{id}")
    public Boolean deleteOffer(
            @PathVariable Long id,
            Authentication authentication
    ) {

        return offer_Repo.deleteOffer(
                id,
                authentication
        );
    }

    // ========================================
    // LISTA AKTYWNYCH OGŁOSZEŃ
    // ========================================

    @GetMapping
    public List<Offer> getOffers(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) Long userId,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {

        return offer_Repo.searchOffers(
                q,
                category,
                minPrice,
                maxPrice,
                userId,
                sortBy,
                direction,
                page,
                size
        );
    }
}
