
package com.market.backend_market.controllers;

import com.market.backend_market.magazynOfert.Offer_Repo;
import com.market.backend_market.uslugi.Image_Service;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/images")
public class Image_Upload_Controller {

    private final Image_Service imageService;
    private final Offer_Repo offerRepo;

    public Image_Upload_Controller(
            Image_Service imageService,
            Offer_Repo offerRepo
    ) {
        this.imageService = imageService;
        this.offerRepo = offerRepo;
    }

    @PostMapping("/upload/{offerId}")
    public ResponseEntity<Map<String, Object>> upload(
            @PathVariable Long offerId,
            @RequestParam("file") MultipartFile file,
            Authentication authentication
    ) {
        Long currentUserId =
                offerRepo.getCurrentUserId(authentication);

        var offer = offerRepo.findById(offerId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Ogłoszenie nie istnieje"
                        )
                );

        // Sprawdzenie właściciela ogłoszenia
        // Wymaga getUser_id() w klasie Offer.
        if (offer.getUser_id() != currentUserId.intValue()) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Nie jesteś właścicielem ogłoszenia"
            );
        }

        // Zapis zdjęcia
        String filename = imageService.saveImage(
                file,
                offerId
        );

        boolean saved = offerRepo.setOfferImage(
                offerId.intValue(),
                filename
        );

        if (!saved) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Nie udało się przypisać zdjęcia"
            );
        }

        return ResponseEntity.ok(Map.of(
                "filename", filename,
                "imageUrl", "/api/images/" + filename,
                "offerId", offerId
        ));
    }
}
