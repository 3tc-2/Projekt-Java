import "../styles/listing.css";

function Listing({ listing = {} }) {
  return (
    <div className="listing-card">
      {listing.image && (
        <img
          className="listing-card__image"
          src={listing.image}
          alt={listing.title || ""}
        />  
      )}
      <div className="listing-card__content">
        <div className="listing-card__header">
          <h2 className="listing-card__title">{listing.title}</h2>
          <span className="listing-card__category">{listing.category}</span>
        </div>
        <p className="listing-card__description">{listing.description}</p>
        <div className="listing-card__footer">
          <span className="listing-card__price">{listing.price}</span>
        </div>
      </div>
    </div>
  );
}

export default Listing;