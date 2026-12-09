# Wisniet ↔ backend Market

## Co jest podłączone do backendu
| Funkcja w aplikacji | Endpoint |
| --- | --- |
| Rejestracja | `POST /api/auth/register`, potem automatyczny `login` |
| Logowanie | `POST /api/auth/login` (sesja `JSESSIONID`) |
| Sprawdzenie sesji przy starcie, profil | `GET /api/auth/me` |
| Wylogowanie | `POST /api/auth/logout` |
| Lista produktów, wyszukiwarka, kategorie | `GET /api/offers?q=&category=&size=100` |

Nadal lokalnie (backend nie ma takich endpointów): ulubione, koszyk, powiadomienia, „Kup teraz”.

## Uruchomienie
1. Włącz MariaDB (baza `market_baza`) i backend (`mvnw spring-boot:run`, port 8080).
   Ustaw `MARKET_MAIL_USERNAME` i `MARKET_MAIL_PASSWORD` (potrzebne do resetu hasła).
2. Ustaw adres backendu w `gradle.properties`:
   - emulator: `apiBaseUrl=http://10.0.2.2:8080` (domyślnie)
   - telefon: `apiBaseUrl=http://<IP_komputera>:8080` (ta sama sieć Wi-Fi, port 8080 odblokowany w firewallu)
   Sprawdź w przeglądarce telefonu: `http://<IP>:8080/api/auth/csrf` powinno zwrócić JSON z tokenem.
3. Zsynchronizuj Gradle i uruchom aplikację.

## Ważne
- Ogłoszenia w bazie powinny mieć kategorie dokładnie: `Kobiety`, `Mężczyźni`, `Dzieci`, `Elektronika`, `Dom`
  (backend filtruje po dokładnej nazwie).
- Backend nie ma rozmiaru, marki, zdjęć ani nazwy sprzedawcy - aplikacja pokazuje kategorię
  i „użytkownik #id”.
- Hasło: min. 8 znaków; login: 3–50 znaków (litery, cyfry, `.` `_` `-`).
- Ruch HTTP jest dozwolony tylko na czas developmentu (`res/xml/network_security_config.xml`).
  Przed publikacją: HTTPS.
- Reset hasła: link z maila prowadzi do strony webowej (`market.frontend.reset-url`), nie do aplikacji.

## Nowe pliki
`net/ApiClient.java` (OkHttp, CSRF, sesja), `net/PersistentCookieJar.java`, `net/AuthApi.java`,
`WisnietApp.java`, `res/xml/network_security_config.xml`.
