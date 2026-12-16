import { createContext, useCallback, useContext, useEffect, useMemo, useState } from "react";

// Backend nie ma jeszcze endpointów koszyka ani polubień, więc stan trzymamy w przeglądarce.
// W localStorage lądują tylko dane ogłoszeń (id, tytuł, cena...), żadnych danych logowania.
const CART_KEY = "wisniet-cart";
const FAVORITES_KEY = "wisniet-favorites";

function readList(key) {
  try {
    const parsed = JSON.parse(localStorage.getItem(key));
    return Array.isArray(parsed)
      ? parsed.filter((item) => item && typeof item === "object" && item.id !== undefined)
      : [];
  } catch {
    return [];
  }
}

function writeList(key, items) {
  try {
    localStorage.setItem(key, JSON.stringify(items));
  } catch {
    // Brak dostępu do localStorage: stan działa do końca sesji.
  }
}

function snapshot(listing) {
  return {
    id: listing.id,
    title: listing.title,
    description: listing.description,
    price: listing.price,
    priceValue: listing.priceValue,
    category: listing.category,
  };
}

function toggleIn(items, listing) {
  return items.some((item) => item.id === listing.id)
    ? items.filter((item) => item.id !== listing.id)
    : [...items, snapshot(listing)];
}

const ShopContext = createContext(null);

export function ShopProvider({ children }) {
  const [cart, setCart] = useState(() => readList(CART_KEY));
  const [favorites, setFavorites] = useState(() => readList(FAVORITES_KEY));

  useEffect(() => writeList(CART_KEY, cart), [cart]);
  useEffect(() => writeList(FAVORITES_KEY, favorites), [favorites]);

  const toggleCart = useCallback((listing) => setCart((items) => toggleIn(items, listing)), []);
  const toggleFavorite = useCallback(
    (listing) => setFavorites((items) => toggleIn(items, listing)),
    [],
  );
  const addToCart = useCallback(
    (listing) =>
      setCart((items) =>
        items.some((item) => item.id === listing.id) ? items : [...items, snapshot(listing)],
      ),
    [],
  );
  const removeFromCart = useCallback(
    (id) => setCart((items) => items.filter((item) => item.id !== id)),
    [],
  );

  const value = useMemo(() => {
    const cartIds = new Set(cart.map((item) => item.id));
    const favoriteIds = new Set(favorites.map((item) => item.id));
    return {
      cart,
      favorites,
      isInCart: (id) => cartIds.has(id),
      isFavorite: (id) => favoriteIds.has(id),
      toggleCart,
      toggleFavorite,
      addToCart,
      removeFromCart,
    };
  }, [cart, favorites, toggleCart, toggleFavorite, addToCart, removeFromCart]);

  return <ShopContext.Provider value={value}>{children}</ShopContext.Provider>;
}

// eslint-disable-next-line react-refresh/only-export-components
export function useShop() {
  const context = useContext(ShopContext);
  if (!context) {
    throw new Error("useShop musi być użyty wewnątrz <ShopProvider>");
  }
  return context;
}
