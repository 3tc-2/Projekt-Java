import { Link } from "react-router-dom";
import Listing from "../components/Listing.jsx";
import { useShop } from "../context/ShopContext.jsx";
import "../styles/shop.css";

export default function Favorites() {
  const { favorites } = useShop();

  return (
    <main className="shop-page">
      <div className="shop-page__inner">
        <Link className="shop-back" to="/">
          ← Wróć do ogłoszeń
        </Link>
        <h1 className="shop-title">Ulubione</h1>

        {favorites.length === 0 ? (
          <p className="shop-empty">
            Nie masz jeszcze ulubionych.
            <br />
            Kliknij serduszko przy produkcie.
          </p>
        ) : (
          <div className="content" style={{ padding: 0 }}>
            {favorites.map((listing) => (
              <Listing key={listing.id} listing={listing} />
            ))}
          </div>
        )}
      </div>
    </main>
  );
}
