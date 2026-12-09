# Market — aktualna dokumentacja endpointów API

Aktualizacja: 9 grudnia 2026 r. Na podstawie przesłanych `AuthController.java`, `Offers_Controller.java`, `User_Controller.java` oraz `Offer_Repo.java`. Funkcje wersjonowania sesji opisano jako wymagające wdrożenia i weryfikacji po odzyskaniu zmian z nieudanego commita.

## Połączenie i uwierzytelnianie

- Backend lokalnie: `http://localhost:8080`.
- Backend z innego komputera w LAN (wcześniej używany adres — zweryfikuj aktualny IP): `http://192.168.0.174:8080`.
- W React z proxy Vite używaj ścieżek względnych `/api/...`.
- Format żądań z treścią: `Content-Type: application/json`.
- Logowanie przez `login` i `haslo`, bez JWT; utrzymywanie sesji przez cookie `JSESSIONID`.
- W przeglądarce przy wywołaniach API ustaw `credentials: "include"`.
- Dla POST, PUT, PATCH i DELETE wysyłaj `X-CSRF-TOKEN` pobrany z `GET /api/auth/csrf`, korzystając z tej samej sesji/cookie. Po zalogowaniu pobierz CSRF ponownie.
- Nie mieszaj w jednej sesji żądań pod `localhost` i adresem LAN.
- Według ostatniej pokazanej konfiguracji Spring Security tylko wymienione endpointy uwierzytelniania są publiczne. W szczególności GET `/api/offers` i GET `/exist/{login}` wymagają sesji, dopóki reguły bezpieczeństwa nie zostaną zmienione.

## Spis endpointów — uwierzytelnianie

| Metoda | Endpoint | Dostęp | Opis |
| --- | --- | --- | --- |
| GET | `/api/auth/csrf` | Publiczny | Pobranie tokenu CSRF |
| POST | `/api/auth/register` | Publiczny | Rejestracja użytkownika |
| POST | `/api/auth/login` | Publiczny | Logowanie i utworzenie sesji |
| GET | `/api/auth/me` | Zalogowany | Dane aktualnego użytkownika |
| POST | `/api/auth/logout` | Zalogowany | Wylogowanie, unieważnienie sesji |
| POST | `/api/auth/change-password` | Zalogowany | Zmiana hasła z podaniem starego |
| POST | `/api/auth/forgot-password` | Publiczny | Wysłanie linku resetowania hasła |
| POST | `/api/auth/reset-password` | Publiczny | Ustawienie hasła na podstawie tokenu |
| GET | `/exist/{login}` | Zalogowany* | Sprawdzenie zajętości loginu |

* Przy ostatniej znanej konfiguracji `anyRequest().authenticated()`.

### GET `/api/auth/csrf`

Bez Body. Przykładowa odpowiedź HTTP 200:

```json
{"headerName":"X-CSRF-TOKEN","token":"TOKEN_Z_SERWERA"}
```

### POST `/api/auth/register`

```json
{
  "imie": "Jan",
  "nazwisko": "Kowalski",
  "login": "jan123",
  "haslo": "Test12345",
  "email": "jan@example.com"
}
```

Sukces HTTP 201:

```json
{"message":"Użytkownik został zarejestrowany","userId":1}
```

Błędy walidacji HTTP 400; w przypadku konfliktów unikalności na poziomie bazy możliwe 409 według globalnego handlera. Rejestracja nie loguje automatycznie.

### POST `/api/auth/login`

```json
{"login":"jan123","haslo":"Test12345"}
```

Sukces HTTP 200:

```json
{"message":"Zalogowano pomyślnie","userId":1,"login":"jan123"}
```

Złe hasło/login: HTTP 401. Brak danych: HTTP 400. Po pięciu nieudanych próbach z tego samego IP kolejna próba może otrzymać HTTP 429 i nagłówek `Retry-After`. Po sukcesie odśwież CSRF.

### GET `/api/auth/me`

Bez Body. Sukces HTTP 200:

```json
{"userId":1,"login":"jan123","imie":"Jan","nazwisko":"Kowalski","email":"jan@example.com"}
```

Brak ważnej sesji: HTTP 401.

### POST `/api/auth/logout`

Bez Body, wymaga CSRF. Sukces HTTP 200:

```json
{"message":"Wylogowano"}
```

Po wylogowaniu `GET /api/auth/me` powinien zwrócić HTTP 401.

### POST `/api/auth/change-password`

Wymaga sesji i CSRF:

```json
{"oldPassword":"Test12345","newPassword":"NoweHaslo123"}
```

Sukces HTTP 200:

```json
{"message":"Hasło zostało zmienione. Zaloguj się ponownie."}
```

Nieprawidłowe dane lub stare hasło: HTTP 400 (wg bieżącego kontrolera). Po zmianie bieżąca sesja zostaje unieważniona.

### POST `/api/auth/forgot-password`

Publiczny, ale wymaga CSRF:

```json
{"email":"jan@example.com"}
```

HTTP 200:

```json
{"message":"Jeśli konto istnieje, wysłaliśmy instrukcję resetowania hasła."}
```

Odpowiedź nie potwierdza, czy dane konto istnieje ani czy e-mail dotarł. Link jest wysyłany tylko dla istniejącego adresu.

### POST `/api/auth/reset-password`

Publiczny, ale wymaga CSRF:

```json
{"token":"TOKEN_Z_WIADOMOSCI","newPassword":"NoweHaslo456"}
```

HTTP 200:

```json
{"message":"Hasło zostało zmienione. Możesz się zalogować."}
```

Brak, nieważny, wykorzystany lub wygasły token: HTTP 400. Token resetowania jest jednorazowy i ważny 15 minut, zgodnie z implementacją repozytorium i serwisu opisaną w projekcie. Nie zapisuj tokenu w logach.

### GET `/exist/{login}`

Przykład: `GET /exist/jan123`. Bez Body. Zwraca zwykły tekst `exist` albo `not exist` (HTTP 200); nie zwraca JSON. Przy ostatnich regułach Spring Security wymaga zalogowania.

## Spis endpointów — ogłoszenia

| Metoda | Endpoint | Opis |
| --- | --- | --- |
| GET | `/api/offers` | Lista, wyszukiwanie, filtrowanie, sortowanie, paginacja |
| GET | `/api/offers/findById?id=1` | Pobranie ogłoszenia po ID |
| GET | `/api/offers/findByName?name=Rower` | Szukanie fragmentu tytułu |
| GET | `/api/offers/findByCategory?category=Sport` | Wyszukiwanie dokładnej kategorii |
| GET | `/api/offers/findByUserId?userId=1` | Ogłoszenia użytkownika |
| POST | `/api/offers/addOffer` | Dodanie własnego ogłoszenia |
| PUT | `/api/offers/updateOffer` | Edycja własnego ogłoszenia |
| DELETE | `/api/offers/deleteOffer/{id}` | Usunięcie własnego ogłoszenia |

Według ostatniej pokazanej konfiguracji Security wszystkie wymienione endpointy ogłoszeń wymagają sesji. POST/PUT/DELETE wymagają także CSRF. Z przesłanego kontrolera operacje dodania, edycji i usunięcia zwracają wartości JSON `true` lub `false`, zazwyczaj z HTTP 200; `false` oznacza brak sukcesu operacji. Po refaktoryzacji odpowiedzi/statusy mogą być inne.

### GET `/api/offers`

Parametry opcjonalne:

| Parametr | Typ | Domyślnie |
| --- | --- | --- |
| `q` | tekst | brak |
| `category` | tekst | brak |
| `minPrice` | liczba | brak |
| `maxPrice` | liczba | brak |
| `userId` | liczba | brak |
| `sortBy` | `id`, `price`, `title`, `category` (także odpowiedniki nazw PL w repo) | `id` |
| `direction` | `asc` lub `desc` | `asc` |
| `page` | liczba całkowita od 0 | `0` |
| `size` | liczba całkowita | `20` |

Rozmiar strony jest w repo ograniczany do 1–100. Wynik to tablica obiektów `Offer`.

Przykłady:

```http
GET /api/offers?q=rower&category=Sport&minPrice=100&maxPrice=1000
GET /api/offers?sortBy=price&direction=desc
GET /api/offers?page=0&size=5
```

### POST `/api/offers/addOffer`

Przykładowy JSON zgodny z nazwami używanymi w kodzie `Offer_Repo` i `Offer_Row_Mapper`, przy założeniu standardowego mapowania Jackson w `Offer.java`:

```json
{"title":"Rower górski","description":"Dobry stan","kategory":"Sport","price":500.0}
```

Właściciel powinien być ustalany z zalogowanej sesji, nie z pola `user_id` podanego przez klienta. Klasa `Offer.java` nie została osobno udostępniona do ostatecznej weryfikacji adnotacji JSON.

### PUT `/api/offers/updateOffer`

```json
{"id":1,"title":"Rower po aktualizacji","description":"Nowy opis","kategory":"Sport","price":650.0}
```

`id` to ID **ogłoszenia**, nie użytkownika. W metodzie JDBC `editOffer` piąty parametr zapytania `UPDATE` musi używać `offer.getId()` (w pierwotnej wersji znaleziono pomyłkę `getUser_id()`). Edycja musi należeć do zalogowanego użytkownika.

### DELETE `/api/offers/deleteOffer/{id}`

Przykład: `DELETE /api/offers/deleteOffer/1`; bez Body. `id` to ID własnego testowego ogłoszenia. Przy sukcesie `true`, a gdy ogłoszenie nie istnieje lub nie należy do zalogowanego użytkownika — `false` według kontrolera.

### GET `/api/offers/findById`

W aktualnie udostępnionym kontrolerze brak rekordu zwraca `null`, a nie jawne HTTP 404. Warto to dopracować przed wdrożeniem produkcyjnym.

## Wersjonowanie sesji — zmiany z 2 grudnia

Mechanizm `session_version` w tabeli `Uzytkownicy` i `SessionVersionFilter` był przygotowywany, aby unieważniać wszystkie sesje po zmianie lub resecie hasła. Sesja przechowuje `SESSION_VERSION`, a backend porównuje ją z wartością w bazie. Gdy wersje się różnią, kolejny chroniony request powinien zwrócić HTTP 401 i wymusić nowe logowanie.

**Status: do zweryfikowania po odzyskaniu zmian z nieudanego commita.** Nie zakładaj, że funkcja działa w aktualnie uruchomionej wersji backendu bez testu dwóch osobnych sesji.

## Przykładowy scenariusz Postman

1. `GET /api/auth/csrf` → HTTP 200; zapisz `token`.
2. `POST /api/auth/login` z danymi testowego użytkownika i nagłówkiem `X-CSRF-TOKEN` → HTTP 200.
3. `GET /api/auth/csrf` ponownie → nowy token.
4. `GET /api/auth/me` → HTTP 200.
5. `GET /api/offers` → HTTP 200 i tablica wyników.
6. `POST /api/offers/addOffer` → `true`, sprawdź nowy rekord w GET.
7. `PUT /api/offers/updateOffer` → `true`, sprawdź edycję.
8. `DELETE /api/offers/deleteOffer/{id}` → `true`, sprawdź brak rekordu.
9. `POST /api/auth/change-password` → HTTP 200, bieżąca sesja wylogowana.
10. `GET /api/auth/me` ze starą sesją → HTTP 401.
11. Dla kontroli innych sesji wykorzystaj dwa niezależne zestawy cookies na dwóch urządzeniach i zweryfikuj `401` po zmianie hasła.

W Postmanie automatyczny zapis CSRF w **Scripts → Post-response** dla GET `/api/auth/csrf`:

```javascript
const csrf = pm.response.json();
pm.collectionVariables.set("csrfToken", csrf.token);
```

## Statusy i problemy

| HTTP | Znaczenie |
| --- | --- |
| 200 | Poprawna operacja (niektóre endpointy ofert dodatkowo zwracają `true`/`false`) |
| 201 | Rejestracja zakończona sukcesem |
| 400 | Błędne dane, brak parametru lub niepoprawny token resetowania |
| 401 | Brak ważnego logowania, zły login/hasło lub unieważniona sesja |
| 403 | Zwykle brak lub nieważny token CSRF |
| 409 | Konflikt unikalności obsłużony przez globalny handler |
| 429 | Blokada po nadmiernej liczbie nieudanych prób logowania |
| 500 | Błąd backendu lub bazy — sprawdź logi |

## Bezpieczeństwo i ograniczenia

- HTTP w LAN jest wyłącznie rozwiązaniem testowym. Przed publikacją potrzebny jest HTTPS, odpowiednia konfiguracja cookies oraz CORS.
- Publiczne przeglądanie ogłoszeń nie jest obecnie zagwarantowane przez ostatnią znaną konfigurację Spring Security; należy wyraźnie dopuścić wymagane GET, jeśli ma działać bez konta.
- Zabezpieczenia żądań modyfikujących ogłoszenia muszą weryfikować właściciela po stronie backendu.
- Nie zapisuj haseł, tokenów resetowania ani ciasteczek sesyjnych do repozytorium Git.
