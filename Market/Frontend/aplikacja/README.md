# WIŚNIET: frontend (React + Vite)

## Uruchomienie

```bash
npm install
npm run dev
```

Strona działa pod `http://localhost:5173` (albo `http://<twoje-IP>:5173` w sieci lokalnej).
Backend (Spring Boot, port 8080) musi być uruchomiony wcześniej.

Inne polecenia: `npm run build` (wersja produkcyjna), `npm run lint`.

## Połączenie z backendem

Przeglądarka rozmawia tylko z Vite, a Vite przekazuje wszystkie żądania `/api/...`
do backendu (proxy w `vite.config.js`). Dzięki temu sesja (ciasteczko `JSESSIONID`)
i token CSRF działają bez problemów z CORS.

Domyślnie backend jest na `http://192.168.0.84:8080`. Jeśli adres się zmieni,
skopiuj `.env.example` do `.env.local`, odkomentuj `BACKEND_URL` i wpisz nowy adres.
Po zmianie zrestartuj `npm run dev`.

Nie wpisuj adresu backendu na sztywno w `src/api/api.js`. Przeglądarka połączy się
wtedy z backendem bezpośrednio i logowanie przestanie działać.

## Struktura

```
src/
  main.jsx               start aplikacji (Router + AuthProvider)
  App.jsx                lista tras (/, /login, /signup)
  api/api.js             komunikacja z backendem (CSRF, sesja, ogłoszenia)
  context/AuthContext.jsx  stan zalogowanego użytkownika (useAuth)
  pages/                 HomePage, Login, Signup
  components/Listing.jsx karta ogłoszenia
  styles/                homepage.css, auth.css, listing.css
  assets/images/         obrazki
public/favicon.svg
```

## Motyw (ciemny / jasny)

Domyślnie włączony jest ciemny motyw (paleta z materiałów referencyjnych). Zmiana motywu: strona `/profil`, sekcja Motyw.
Wybór jest zapamiętywany w `localStorage` pod kluczem `wisniet-theme`. Kolory obu motywów są w jednym miejscu: `src/styles/theme.css` (zmienne `--color-*`).

## Koszyk i ulubione

Strony `/koszyk` i `/ulubione`. Backend nie ma jeszcze takich endpointów, więc stan jest w `localStorage` (klucze `wisniet-cart`, `wisniet-favorites`, kod w `src/context/ShopContext.jsx`). Przycisk „Zamów” nie wysyła jeszcze nic na serwer.
