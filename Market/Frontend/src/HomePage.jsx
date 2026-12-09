
import "./homepage.css";
import Listing from "./Listing.jsx";
import { Link } from "react-router-dom";


const listings = [
  {
    id: 1,
    image: "./src/assets/kosiarka.png",
    title: "Listing 1",
    description: "This is the description for Listing 1",
    price: "$100",
    category: "Category 1",
  },
  {
    id: 2,
    image: "./src/assets/kosiarka 2.png",
    title: "Listing 2",
    description: "This is the description for Listing 2",
    price: "$200",
    category: "Category 2",
  },
    {
    id: 3,
    image: "./src/assets/kosiarka 3.png",
    title: "Listing 3",
    description: "This is the description for Listing 3",
    price: "$300",
    category: "Category 3",
  },

];

function HomePage() {

  
  return (
    <div className="page-shell">
      <header className="header">
        <img  className="brand-image" />

        <div className="brand-name">WIŚNIET</div>

        <div className="search-bar">
          <select aria-label="Wybierz kategorię">
            <option value="option1">Option 1</option>
            <option value="option2">Option 2</option>
            <option value="option3">Option 3</option>
          </select>
          <input type="text" placeholder="Search..." />
          <button onClick={() => {}} type="button">Search</button>
        </div>

        <Link to="/login" className="login-button">
          Zaloguj się | Zarejestruj się
        </Link>
      </header>
      <div className="content">
        {listings.map((listing) => (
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