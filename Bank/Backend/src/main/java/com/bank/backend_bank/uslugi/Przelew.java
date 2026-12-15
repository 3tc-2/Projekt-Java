package com.bank.backend_bank.uslugi;


import com.bank.backend_bank.magazynKlientow.bazaDanychKont;
import com.bank.backend_bank.models.Konto;
import com.bank.backend_bank.models.Tranzakcja;
import jakarta.transaction.Transactional;


import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Objects;

@Service
public class Przelew {

    private final bazaDanychKont bazaDanych;

    Przelew(bazaDanychKont bazaDanych) {
        this.bazaDanych = bazaDanych;
    }

    // START TRANSACTION / rollback / commit - wyjątek powoduje rollback,
    // brak wyjątku kończy się commitem.

    @Transactional
    public boolean wykonajPrzelew(Long idNadawcy, Long idOdbiorcy, BigDecimal kwota) {
        if (Objects.equals(idNadawcy, idOdbiorcy)) {
            throw new IllegalArgumentException("ID nie moga byc takie same");
        }

        Konto nadawca = this.bazaDanych.findFirstByKlient_IdKlienta(idNadawcy)
                .orElseThrow(() -> new IllegalArgumentException("Nieznaleziono nadawcy"));

        Konto odbiorca = this.bazaDanych.findFirstByKlient_IdKlienta(idOdbiorcy)
                .orElseThrow(() -> new IllegalArgumentException("Nieznaleziono odbiorca"));

        return wykonajPrzelewNaKontach(nadawca, odbiorca, kwota);
    }

    @Transactional
    public boolean wykonajPrzelewNaKontach(Long idKontaNadawcy, Long idKontaOdbiorcy, BigDecimal kwota) {
        if (idKontaNadawcy == null || idKontaOdbiorcy == null) {
            throw new IllegalArgumentException("ID kont nie moga byc puste");
        }

        if (Objects.equals(idKontaNadawcy, idKontaOdbiorcy)) {
            throw new IllegalArgumentException("Konta nie moga byc takie same");
        }

        Konto nadawca;
        Konto odbiorca;

        // Locki zawsze w tej samej kolejności (od mniejszego ID), żeby uniknąć deadlocka
        // przy przelewach w przeciwnych kierunkach.
        if (idKontaNadawcy < idKontaOdbiorcy) {
            nadawca = findKonto(idKontaNadawcy, "Nie znaleziono konta nadawcy");
            odbiorca = findKonto(idKontaOdbiorcy, "Nie znaleziono konta odbiorcy");
        } else {
            odbiorca = findKonto(idKontaOdbiorcy, "Nie znaleziono konta odbiorcy");
            nadawca = findKonto(idKontaNadawcy, "Nie znaleziono konta nadawcy");
        }

        return wykonajPrzelewNaKontach(nadawca, odbiorca, kwota);
    }

    private Konto findKonto(Long idKonta, String komunikat) {
        return this.bazaDanych.findByIdLock(idKonta)
                .orElseThrow(() -> new IllegalArgumentException(komunikat));
    }

    private boolean wykonajPrzelewNaKontach(Konto nadawca, Konto odbiorca, BigDecimal kwota) {
        if (kwota == null) {
            throw new IllegalArgumentException("Kwota nie moze byc pusta");
        }

        if (nadawca.getTypKonta() == null || odbiorca.getTypKonta() == null
                || nadawca.getTypKonta() != odbiorca.getTypKonta()) {
            throw new IllegalArgumentException("Nie mozna wykonac przelewu miedzy roznymi typami kont");
        }

        if (nadawca.getSaldo().compareTo(kwota) < 0) {
            throw new IllegalArgumentException("Retard");
        }

        if (!nadawca.odejmijSrodki(kwota)) {
            throw new IllegalArgumentException("blad po stronie fukcji odejmij srodki (nadawca)");
        }

        if (!odbiorca.dodajSrodki(kwota)) {
            throw new IllegalArgumentException("blad po stronie fukcji dodaj srodki (odbiorca)");
        }

        Tranzakcja historia = new Tranzakcja(nadawca, odbiorca, kwota);

        nadawca.dodajWychodzacaTranzakcje(historia);
        odbiorca.dodajPrzychodzacaTranzakcje(historia);

        return true;
    }

}
