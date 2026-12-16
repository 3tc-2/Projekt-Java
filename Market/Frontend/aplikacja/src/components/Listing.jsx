import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { useShop } from "../context/ShopContext.jsx";
import { HeartIcon } from "./Icons.jsx";
import "../styles/listing.css";

function Listing({ listing = {} }) {
  const navigate = useNavigate();
  const { isFavorite, isInCart, toggleFavorite, toggleCart, addToCart } = useShop();
  // loading -> wiśnia w tle, loaded -> zdjęcie, error -> zostaje wiśnia
  const [imageState, setImageState] = useState("loading");

  const favorite = isFavorite(listing.id);
  const inCart = isInCart(listing.id);
  const showImage = Boolean(listing.image) && imageState !== "error";

  function handleBuyNow() {
    addToCart(listing);
    navigate("/koszyk");
  }

  return (
    <div className="listing-card">
      <div className="listing-card__media">
        <div className="listing-card__placeholder" aria-hidden="true" />
        {showImage && (
          <img
            className={`listing-card__image${imageState === "loaded" ? " listing-card__image--loaded" : ""}`}
            src={listing.image}
            alt={listing.title || ""}
            loading="lazy"
            onLoad={() => setImageState("loaded")}
            onError={() => setImageState("error")}
          />
        )}
        <button
          type="button"
          className={`listing-card__like${favorite ? " listing-card__like--active" : ""}`}
          aria-pressed={favorite}
          aria-label={favorite ? "Usuń z ulubionych" : "Dodaj do ulubionych"}
          onClick={() => toggleFavorite(listing)}
        >
          <HeartIcon filled={favorite} />
        </button>
      </div>
      <div className="listing-card__content">
        <div className="listing-card__header">
          <h2 className="listing-card__title">{listing.title}</h2>
          <span className="listing-card__category">{listing.category}</span>
        </div>
        <p className="listing-card__description">{listing.description}</p>
        <div className="listing-card__footer">
          <span className="listing-card__price">{listing.price}</span>
          <div className="listing-card__actions">
            <button
              type="button"
              className="listing-card__button listing-card__button--secondary"
              onClick={() => toggleCart(listing)}
            >
              {inCart ? "Usuń z koszyka" : "Do koszyka"}
            </button>
            <button
              type="button"
              className="listing-card__button"
              onClick={handleBuyNow}
            >
              Kup teraz
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}

export default Listing;
