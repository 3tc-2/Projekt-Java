# Market – scalony backend (wersja robocza)

Projekt `Backend.zip` zawierał dwa kompletne drzewa źródeł. Zostały scalone w jeden projekt Spring Boot:

- źródło bazowe: `Backend/src/main/java/com/market/backend_market/` (obrazy),
- ze zagnieżdżonego `Backend/src/main/java/com/market/Backend/...` dołączono `Wallet_Repo`, `Wallet_Controller`, `PurchaseService`, `Purchase_Controller`, `DepositService`, `Deposit_Controller`,
- `UserService` zachowuje walidację z wersji obrazów oraz transakcyjne tworzenie portfela z wersji płatności,
- zachowano `Image_Controller`, `Image_Service`, `Offer.adres_zdjecia`, `Offer_Repo.setOfferImage`; poprawiono katalog zdjęć na konfigurowalny przez `app.upload.dir` i nazwy tabel,
- usunięto zagnieżdżony duplikat projektu z `src/main/java/com/market/Backend` oraz artefakty `target`.

## Uruchomienie
1. Zrób kopię istniejącego projektu i bazy.
2. Otwórz ten folder (z `pom.xml`) w IntelliJ jako projekt Maven.
3. Przejrzyj `sql/01_scalenie_sprawdz_i_wykonaj.sql`; polecenia ALTER są zakomentowane, włącz tylko te potrzebne.
4. Wykonaj `sql/02_testowe_pieniadze.sql` tylko w lokalnej bazie testowej.
5. Skonfiguruj bazę oraz `MARKET_MAIL_USERNAME`, `MARKET_MAIL_PASSWORD` (jeśli korzystasz z resetu hasła).
6. Uruchom Maven `test` i aplikację; sprawdź rejestrację, logowanie, zmianę hasła, zdjęcia, saldo, doładowanie SQL i zakupy.

## Istotne uwagi
- `SessionVersionFilter` NIE jest obecny w obu dostarczonych drzewach źródłowych. Zmiana hasła zwiększa `session_version`, ale nie wyloguje automatycznie pozostałych sesji bez filtra.
- `Image_Service` istnieje, lecz nie znaleziono endpointu HTTP uploadu zdjęć. Zachowano możliwość odczytu zdjęć oraz zapis w serwisie, nie dodawano nieuzgodnionego interfejsu uploadu.
- Integracja z bankiem (webhook) nie została dodana do uruchamianego projektu; płatności testujemy przez procedurę SQL.
- Brak zdalnego uruchomienia bazy i brak potwierdzonego zintegrowanego testu funkcjonalnego.
- `02_testowe_pieniadze.sql` jest wyłącznie do lokalnych testów — nie wdrażaj procedury w produkcji.


## Porządek plików
W tej paczce usunięto cztery nadmiarowe dokumenty Markdown z katalogu `src/main/java`. Pozostały wszystkie klasy Java, pliki SQL, konfiguracja Mavena i testy.
