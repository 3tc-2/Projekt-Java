
import { useEffect, useState } from "react";
import "../styles/homepage.css";
import Listing from "../components/Listing.jsx";
import { Link } from "react-router-dom";
import { getOffers } from "../api/api.js";
import logo from "../assets/images/logo.png";
import { CartIcon, HeartIcon } from "../components/Icons.jsx";
import { useShop } from "../context/ShopContext.jsx";
import { formatPrice } from "../utils/price.js";
import { useAuth } from "../context/AuthContext.jsx";

// Backend nie ma endpointu z listą kategorii, więc trzymamy ją tutaj.
// "value" musi być zapisane dokładnie tak, jak w kolumnie `kategoria` w bazie.
const CATEGORIES = [
  { value: "", label: "Wszystkie kategorie" },
  { value: "Elektronika", label: "Elektronika" },
  { value: "Dom", label: "Dom" },
  { value: "Sport", label: "Sport" },
  { value: "Odziez", label: "Odzież" },
  { value: "Inne", label: "Inne" },
];

// Zamienia ogłoszenie z backendu (Offer) na dane, których oczekuje <Listing>.
function toListing(offer) {
  return {
    id: offer.id,
    title: offer.title,
    description: offer.description,
    price: formatPrice(offer.price),
    priceValue: Number(offer.price) || 0,
    // Gdy backend zacznie zwracać zdjęcie, wpisz tu właściwą nazwę pola.
    image: offer.image,
    category: offer.kategory,
  };
}

function HomePage() {
  const { user, loading: authLoading, logout } = useAuth();
  const { cart, favorites } = useShop();

  // Wartości wpisane w pasku wyszukiwania...
  const [searchText, setSearchText] = useState("");
  const [category, setCategory] = useState("");
  // ...i wartości, według których faktycznie pobraliśmy listę (po kliknięciu Search).
  const [filters, setFilters] = useState({ q: "", category: "" });

  const [listings, setListings] = useState([]);
  const [status, setStatus] = useState("loading"); // loading | ready | error
  const [errorMessage, setErrorMessage] = useState("");

  useEffect(() => {
    let cancelled = false;

    getOffers({ q: filters.q, category: filters.category })
      .then((offers) => {
        if (cancelled) return;
        setListings(offers.map(toListing));
        setStatus("ready");
      })
      .catch((error) => {
        if (cancelled) return;
        setErrorMessage(error.message);
        setStatus("error");
      });

    return () => {
      cancelled = true;
    };
  }, [filters]);

  function handleSearch() {
    setStatus("loading");
    setFilters({ q: searchText.trim(), category });
  }

  return (
    <div className="page-shell">
      <header className="header">
        <img className="brand-image" src={logo} alt="" />

        <div className="brand-name">WIŚNIET</div>

        <div className="search-bar">
          <select
            aria-label="Wybierz kategorię"
            value={category}
            onChange={(event) => setCategory(event.target.value)}
          >
            {CATEGORIES.map((item) => (
              <option key={item.value} value={item.value}>
                {item.label}
              </option>
            ))}
          </select>
          <input
            type="text"
            placeholder="Search..."
            value={searchText}
            onChange={(event) => setSearchText(event.target.value)}
            onKeyDown={(event) => {
              if (event.key === "Enter") handleSearch();
            }}
          />
          <button onClick={handleSearch} type="button">Search</button>
        </div>

        <div className="header-actions">
          {user ? (
            <button type="button" className="login-button" onClick={logout}>
              Cześć, {user.imie} | Wyloguj się
            </button>
          ) : (
            <Link
              to="/login"
              className="login-button"
              // Dopóki nie wiemy, czy sesja jest ważna, nie pokazujemy "Zaloguj się",
              // żeby zalogowany użytkownik nie widział go przez chwilę po odświeżeniu.
              style={authLoading ? { visibility: "hidden" } : undefined}
            >
              Zaloguj się | Zarejestruj się
            </Link>
          )}

          <Link
            to="/ulubione"
            className="icon-link"
            aria-label={`Ulubione (${favorites.length})`}
          >
            <HeartIcon />
            <span>{favorites.length}</span>
          </Link>
          <Link
            to="/koszyk"
            className="icon-link"
            aria-label={`Koszyk (${cart.length})`}
          >
            <CartIcon />
            <span>{cart.length}</span>
          </Link>
          <Link to="/profil" className="profile-link">
            Profil
          </Link>
        </div>
      </header>
      <div className="content">
        {status === "loading" && (
          <p className="content-message">Ładowanie ogłoszeń...</p>
        )}
        {status === "error" && (
          <p className="content-message content-message--error">
            Nie udało się pobrać ogłoszeń. {errorMessage}
          </p>
        )}
        {status === "ready" && listings.length === 0 && (
          <p className="content-message">Brak ogłoszeń do wyświetlenia.</p>
        )}
        {status === "ready" &&
          listings.map((listing) => (
            <Listing key={listing.id} listing={listing} />
          ))}
      </div>
    </div>
  );
}

// id
// cena
// tytuł 
//opis  
//kategoria
// id klienta

export default HomePage;
