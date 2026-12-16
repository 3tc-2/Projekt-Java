import { useState } from "react";
import { Link } from "react-router-dom";
import { useShop } from "../context/ShopContext.jsx";
import { formatPrice } from "../utils/price.js";
import "../styles/shop.css";

export default function Cart() {
  const { cart, removeFromCart } = useShop();
  const [message, setMessage] = useState("");

  const total = cart.reduce((sum, item) => sum + (Number(item.priceValue) || 0), 0);

  return (
    <main className="shop-page">
      <div className="shop-page__inner shop-page__inner--narrow">
        <Link className="shop-back" to="/">
          ← Wróć do ogłoszeń
        </Link>
        <h1 className="shop-title">Koszyk</h1>

        {cart.length === 0 ? (
          <p className="shop-empty">
            Twój koszyk jest pusty.
            <br />
            Dodaj coś z listy ofert.
          </p>
        ) : (
          <ul className="shop-list">
            {cart.map((item) => (
              <li key={item.id} className="shop-item">
                <h2 className="shop-item__title">{item.title}</h2>
                <span className="shop-item__price">{item.price}</span>
                <span className="shop-item__meta">{item.category}</span>
                <button
                  type="button"
                  className="shop-item__remove"
                  onClick={() => removeFromCart(item.id)}
                >
                  Usuń
                </button>
              </li>
            ))}
          </ul>
        )}

        <div className="shop-summary">
          <div>
            <div className="shop-summary__count">{cart.length} szt.</div>
            <div className="shop-summary__total">{formatPrice(total)}</div>
          </div>
          <button
            type="button"
            className="shop-summary__button"
            disabled={cart.length === 0}
            onClick={() =>
              setMessage("Składanie zamówień nie jest jeszcze dostępne w tej wersji aplikacji.")
            }
          >
            Zamów
          </button>
        </div>
        {message && (
          <p className="shop-message" role="status">
            {message}
          </p>
        )}
      </div>
    </main>
  );
}
