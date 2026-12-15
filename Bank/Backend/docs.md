# Dokumentacja API (Backend Bank)

> Źródło: aktualny kod kontrolera `api/KlientControler.java` i konfiguracja `config/SecurityConfig.java`.

## Podstawowe informacje

- **Base URL (lokalnie):** `http://localhost:8080`
- **Format danych:** JSON (`Content-Type: application/json`) dla endpointów REST przyjmujących body.
- **Logowanie:** obsługiwane przez Spring Security (`formLogin`) na endpointzie `POST /login`.
- **Sesja:** aplikacja używa sesji HTTP (`SessionCreationPolicy.IF_REQUIRED`). Po poprawnym logowaniu przegląd/klient powinien zachować cookie sesji (`JSESSIONID`) i wysyłać je przy kolejnych requestach.
- **CSRF:** wyłączone (`csrf.disable()`).
- **HTTP Basic:** wyłączone.

## Uwierzytelnianie i dostępy

### Publiczne endpointy (bez logowania)
- `POST /register`
- `POST /login`
- `GET /test` (w kodzie kontrolera jest zakomentowany, ale jest dopuszczony w SecurityConfig)

### Wymagające logowania (sesja użytkownika)
- `GET /moj-profil`
- `GET /moje-konta`
- `POST /dodajKonto`
- `POST /przelew`

Jeśli niezalogowany użytkownik wywoła endpoint chroniony, `SecurityConfig` zwraca:
- **HTTP 401**
- Body JSON:
```json
{"error":"Musisz się zalogować"}
```

---

## 1. Rejestracja klienta

### `POST /register`
Tworzy nowego klienta w systemie.

### Jak wysłać (JSON body)
`Content-Type: application/json`

```json
{
  "name": "Jan",
  "surname": "Kowalski",
  "email": "jan.kowalski@example.com",
  "password": "TajneHaslo123",
  "pesel": "12345678901",
  "telefon": "123456789"
}
```

### Pola (DTO: `RegisterDTO`)
| Pole | Typ | Wymagane | Opis |
|---|---|---:|---|
| `name` | string | tak | Imię klienta |
| `surname` | string | tak | Nazwisko klienta |
| `email` | string | tak | Email (musi być unikalny) |
| `password` | string | tak | Hasło (zapisywane jako hash BCrypt) |
| `pesel` | string | tak | PESEL (musi być unikalny) |
| `telefon` | string | tak | Numer telefonu (musi być unikalny) |

### Co zwraca
#### Sukces (`200 OK`)
Zwracany jest **numer klienta** (string, 10 cyfr) wygenerowany przez backend.

Przykład odpowiedzi (body tekstowe/JSON string):
```json
"1234567890"
```

#### Błąd walidacji (`400 Bad Request`)
Zwracany jest komunikat błędu jako tekst (string), np.:
- `"Ten adres email jest już zajęty"`
- `"Klient o podanym PESEL już istnieje"`
- `"Ten numer telefonu jest już zajęty"`
- `"W jednym z argumentow znajduje sie null"`

### Jak działa logika po stronie backendu
`KlientUslugi.stworzNowegoKlienta(...)`:
1. Sprawdza unikalność: `mail`, `pesel`, `tel`.
2. Sprawdza czy wymagane pola nie są `null`.
3. Generuje losowy `numerKlienta` (10 cyfr, zakres zaczynający się od `1000000000`) i powtarza losowanie, aż numer będzie unikalny.
4. Hashuje hasło BCrypt (`KoderHasla` / `PasswordEncoder`).
5. Zapisuje klienta do bazy (`bazaDanychKlientow.save(...)`).

> Uwaga: w modelu `Klient` jest metoda `isValidPesel(...)`, ale w aktualnym konstruktorze jej walidacja jest zakomentowana (nie jest wymuszana przy rejestracji).

---

## 2. Logowanie

### `POST /login`
Logowanie jest realizowane przez Spring Security `formLogin` (nie przez JSON body kontrolera).

### Jak wysłać (form-data / x-www-form-urlencoded)
`Content-Type: application/x-www-form-urlencoded`

Parametry:
- `login` — **PESEL** albo **numer klienta**
- `password` — hasło

Przykład (curl):
```bash
curl -X POST http://localhost:8080/login \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "login=12345678901&password=TajneHaslo123" \
  -c cookies.txt
```

### Jak backend sprawdza dane logowania
`SecurityConfig.userDetailsService(...)`:
- szuka klienta po `pesel` **lub** `numerKlienta` (`findByPeselOrNumerKlienta(login, login)`),
- jeśli nie znajdzie -> błąd logowania,
- porównanie hasła wykonuje Spring Security przy użyciu skonfigurowanego `PasswordEncoder` (BCrypt),
- jako username w kontekście security ustawiany jest `numerKlienta` klienta.

### Co zwraca
#### Sukces (`200 OK`)
```json
{"message":"Zalogowano pomyślnie"}
```

#### Błąd logowania (`401 Unauthorized`)
```json
{"error":"Nieprawidłowy PESEL lub hasło"}
```

### Ważna uwaga techniczna
W kodzie istnieje też metoda kontrolera `@PostMapping("/login")` w `KlientControler`, ale ponieważ `SecurityConfig` konfiguruje `formLogin().loginProcessingUrl("/login")`, faktyczne logowanie jest obsługiwane przez filtr Spring Security (form login).

Dodatkowo w projekcie jest `LoginDTO` (`password`, `pesel`, `numerKlienta`), ale nie jest używany przez aktualny flow logowania.

---

## 3. Wylogowanie

### `POST /logout` (domyślne zachowanie Spring Security)
Endpoint skonfigurowany w `SecurityConfig`.

### Co zwraca
- `200 OK` po poprawnym wylogowaniu (bez zdefiniowanego body w kodzie).

---

## 4. Dane zalogowanego użytkownika (profil)

### `GET /moj-profil`
Zwraca podstawowe dane aktualnie zalogowanego klienta.

### Wymagania
- Użytkownik musi być zalogowany (ważna sesja/cookie).

### Jak wysłać
Brak body.

Przykład:
```bash
curl -X GET http://localhost:8080/moj-profil -b cookies.txt
```

### Co zwraca (`200 OK`)
```json
{
  "numerKlienta": "1234567890",
  "imie": "Jan",
  "nazwisko": "Kowalski",
  "email": "jan.kowalski@example.com"
}
```

### Jak backend znajduje użytkownika
- pobiera login z `Authentication.getName()` (w tym projekcie to `numerKlienta`),
- wyszukuje klienta przez `bazaDanychKlientow.findByNumerKlienta(...)`.

---

## 5. Lista kont zalogowanego użytkownika

### `GET /moje-konta`
Zwraca konta należące do aktualnie zalogowanego klienta.

### Wymagania
- Użytkownik musi być zalogowany.

### Jak wysłać
Brak body.

Przykład:
```bash
curl -X GET http://localhost:8080/moje-konta -b cookies.txt
```

### Co zwraca (`200 OK`)
Lista obiektów `KontoDTO`:

```json
[
  {
    "numerKonta": "12123456781234567890123456",
    "saldo": 0,
    "typKonta": "OSOBISTE"
  }
]
```

### Struktura elementu odpowiedzi (`KontoDTO`)
| Pole | Typ | Opis |
|---|---|---|
| `numerKonta` | string | Numer konta (26 cyfr, generowany po stronie backendu) |
| `saldo` | number (BigDecimal) | Aktualne saldo konta |
| `typKonta` | string | Nazwa enum `TypKonta` |

### Jak działa logika po stronie backendu
`KontoUslugi.getMojeKonta(klient)`:
1. Pobiera konta klienta po `idKlienta` (`findByKlient_IdKlienta`).
2. Mapuje encje `Konto` na `KontoDTO` (`KontoDTO.from(...)`).

---

## 6. Utworzenie nowego konta

### `POST /dodajKonto`
Tworzy nowe konto bankowe dla zalogowanego klienta.

### Wymagania
- Użytkownik musi być zalogowany.

### Jak wysłać (JSON body)
`Content-Type: application/json`

```json
{
  "typKonta": "ZLOTY"
}
```

> Uwaga: kontroler oczekuje mapy JSON z kluczem `typKonta` i robi `TypKonta.valueOf(...)`. Wartość musi dokładnie odpowiadać nazwie enum.

### Dozwolone wartości `typKonta` (enum `TypKonta`)
- `EURO`
- `DOLAR`
- `ZLOTY`

### Co zwraca
#### Sukces (`200 OK`)
```json
{
  "message": "Konto zostało utworzone",
  "numerKonta": "12123456781234567890123456",
  "typKonta": "ZLOTY",
  "saldo": 0
}
```

#### Błąd (`400 Bad Request`)
W kodzie kontrolera błędy `IllegalArgumentException` są mapowane na:
```json
{
  "error": "Komunikat błędu"
}
```

Przykładowy komunikat z logiki serwisu:
- `"Klient może posiadać maksymalnie 3 konta"`

Dodatkowo, jeśli `typKonta` ma niepoprawną wartość (niezgodną z enum), `valueOf(...)` rzuci wyjątek `IllegalArgumentException`, więc również zostanie zwrócone `400` z polem `error`.

### Jak działa logika po stronie backendu
`KontoUslugi.dodajKonto(klient, typKonta)`:
1. Pobiera istniejące konta klienta.
2. Sprawdza limit: maksymalnie **3 konta** na klienta.
3. Tworzy nowe `Konto(klient, typKonta)` (saldo początkowe = `0`).
4. Generuje numer konta (NRB-like):
   - stały numer banku: `12345678`
   - 16 losowych cyfr rachunku
   - 2 cyfry kontrolne liczone na podstawie algorytmu modulo 97 (wariant NRB)
   - składa numer jako `CC + 8 cyfr banku + 16 cyfr rachunku` (łącznie 26 znaków)
5. Sprawdza unikalność numeru konta; jeśli istnieje, losuje ponownie.
6. Zapisuje konto w bazie.

---

## 7. Modele / pola istotne dla API (skrót)

### `Klient` (encja)
Najważniejsze pola używane przez API:
- `numerKlienta` (generowany, unikalny, 10 cyfr)
- `imie`, `nazwisko`
- `mail` (unikalny)
- `tel` (unikalny)
- `pesel` (unikalny)
- `hasloHash` (BCrypt)
- `konta` (relacja 1:N)

### `Konto` (encja)
- `numerKonta`
- `saldo` (`BigDecimal`, domyślnie `0`)
- `typKonta` (enum)
- `klient` (właściciel)

### `TypKonta` (enum)
- `EURO`
- `DOLAR`
- `ZLOTY`

Przelew jest dozwolony tylko pomiędzy kontami tego samego typu (np. `ZLOTY` → `ZLOTY`, nie `ZLOTY` → `DOLAR`).

---

## 8. Przelew

### `POST /przelew`
Wykonuje przelew z **wybranego konta** zalogowanego klienta na wskazane konto odbiorcy. Endpoint znajduje się w `api/KlientControler.java` i korzysta z usługi `uslugi/Przelew.java`.

Numer konta źródłowego można skopiować z odpowiedzi `GET /moje-konta`.

### Wymagania
- zalogowana sesja użytkownika (`JSESSIONID`),
- `Content-Type: application/json`.

### Jak wysłać (JSON body)
```json
{
  "numerKontaNadawcy": "26123456780000000000000001",
  "numerKontaOdbiorcy": "12123456780000000000000099",
  "kwota": 100.00
}
```

Pola:
- `numerKontaNadawcy` — numer konta, z którego pobieramy środki,
- `numerKontaOdbiorcy` — numer konta odbiorcy,
- `kwota` — kwota przelewu (liczba, `BigDecimal`), musi być większa od `0`.

Akceptowane są też skrócone nazwy pól:
- zamiast `numerKontaNadawcy`: `numerKonta` lub `kontoZrodlowe`,
- zamiast `numerKontaOdbiorcy`: `numerOdbiorcy` lub `odbiorca`.

Konto źródłowe **musi należeć do zalogowanego użytkownika**. Kontroler sprawdza `konto.getKlient().getIdKlienta()` względem klienta z sesji — w przeciwnym razie zwraca `403 Forbidden`.

Konta nadawcy i odbiorcy **muszą mieć ten sam `typKonta`**. Przelew `ZLOTY → DOLAR`, `DOLAR → EURO` itd. jest odrzucany — nie ma przeliczenia walut.

### Co zwraca

#### Sukces (`200 OK`)
```json
{
  "message": "Przelew wykonany",
  "zKonta": "26123456780000000000000001",
  "naKonto": "12123456780000000000000099",
  "kwota": 100.00
}
```

#### Błąd (`400 Bad Request`)
```json
{
  "error": "Podaj numerKontaNadawcy, numerKontaOdbiorcy i kwotę"
}
```

#### Błąd (`403 Forbidden`)
```json
{
  "error": "Konto nadawcy nie należy do zalogowanego użytkownika"
}
```

Inne możliwe komunikaty błędów:
- `Nie znaleziono nadawcy`
- `Nie znaleziono konta nadawcy`
- `Nie znaleziono konta odbiorcy`
- `Kwota musi być większa od zera`
- błędy zwrócone przez usługę `Przelew`, np. `Konta nie moga byc takie same`, `ID kont nie moga byc puste`, `Nie mozna wykonac przelewu miedzy roznymi typami kont`, `Retard` (niewystarczające saldo).

### Jak działa logika po stronie backendu
Kontroler:
1. pobiera zalogowanego klienta po `numerKlienta`,
2. znajduje konto źródłowe po `numerKontaNadawcy`,
3. sprawdza, czy właścicielem tego konta jest zalogowany użytkownik,
4. znajduje konto odbiorcy po `numerKontaOdbiorcy`,
5. waliduje kwotę (`> 0`),
6. wywołuje `przelew.wykonajPrzelewNaKontach(idKontaNadawcy, idKontaOdbiorcy, kwota)`.

Usługa `Przelew` (metoda `@Transactional`):
- sprawdza, czy ID kont są różne i nie są puste,
- pobiera oba konta z lockiem `PESSIMISTIC_WRITE` w stałej kolejności (od mniejszego ID, żeby uniknąć deadlocka),
- sprawdza, czy `typKonta` nadawcy i odbiorcy jest identyczny,
- sprawdza saldo nadawcy,
- odejmuje środki nadawcy i dodaje odbiorcy,
- tworzy `Tranzakcja` i dopina ją do list transakcji wychodzących/przychodzących.

Jeśli podczas transakcji rzucony zostanie wyjątek, zmiany sald są wycofywane (rollback).

> Stara metoda `wykonajPrzelew(Long idNadawcy, Long idOdbiorcy, BigDecimal kwota)` nadal istnieje i szuka pierwszego konta po `idKlienta`, ale endpoint `POST /przelew` używa wariantu z wybranymi kontami.

---

## 9. Szybki scenariusz testowy (curl)

```bash
# 1) Rejestracja
curl -X POST http://localhost:8080/register \
  -H "Content-Type: application/json" \
  -d '{"name":"Jan","surname":"Kowalski","email":"jan.kowalski@example.com","password":"TajneHaslo123","pesel":"12345678901","telefon":"123456789"}'

# 2) Logowanie (zapisz cookie sesji)
curl -X POST http://localhost:8080/login \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "login=12345678901&password=TajneHaslo123" \
  -c cookies.txt

# 3) Profil
curl -X GET http://localhost:8080/moj-profil -b cookies.txt

# 4) Dodanie konta
curl -X POST http://localhost:8080/dodajKonto \
  -H "Content-Type: application/json" \
  -b cookies.txt \
  -d '{"typKonta":"ZLOTY"}'

# 5) Lista kont
curl -X GET http://localhost:8080/moje-konta -b cookies.txt

# 6) Przelew z wybranego konta (numer z listy z kroku 5)
curl -X POST http://localhost:8080/przelew \
  -H "Content-Type: application/json" \
  -b cookies.txt \
  -d '{"numerKontaNadawcy":"<TWÓJ_NUMER_KONTA>","numerKontaOdbiorcy":"<NUMER_KONTA_ODBIORCY>","kwota":100.00}'
```

## 10. Różnice / uwagi do stanu aktualnego kodu

- `docs.md` zawiera teraz opis oparty na aktualnym kodzie (nie na zakomentowanym HTML z kontrolera).
- `POST /login` działa jako **form login** (parametry `login`, `password`), a nie JSON.
- W kontrolerze `dodajKonto` przyjmuje `Map<String, String>` zamiast `DodajKontoDTO` (DTO istnieje, ale nie jest użyte).
- Logowanie użytkownika po stronie Security używa pola `login` i akceptuje **PESEL lub numer klienta**.
- Odpowiedzi błędów nie są w pełni ujednolicone (czasem string, czasem JSON z `error`, czasem JSON z `message/error` z Security).
