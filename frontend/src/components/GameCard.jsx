import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { cartAPI } from '../services/api';
import { useAuth } from '../context/AuthContext';
import './GameCard.css';

const GameCard = ({ game }) => {
  const navigate = useNavigate();
  const { isAuthenticated, isAdmin } = useAuth();
  const [addingToCart, setAddingToCart] = useState(false);

  const handleAddToCart = async (e) => {
    e.preventDefault();
    e.stopPropagation();
    
    if (!isAuthenticated()) {
      navigate('/login');
      return;
    }

    if (isAdmin()) {
      alert('Администраторы не могут добавлять товары в корзину');
      return;
    }

    if (game.stock === 0) {
      alert('Товар отсутствует на складе');
      return;
    }

    setAddingToCart(true);
    try {
      await cartAPI.add({ gameId: game.id, quantity: 1 });
      alert('Товар добавлен в корзину!');
    } catch (error) {
      alert(error.response?.data?.message || 'Ошибка добавления в корзину');
    } finally {
      setAddingToCart(false);
    }
  };

  return (
    <div className="game-card-wrapper">
      <Link to={`/games/${game.id}`} className="game-card">
        <div className="game-image">
          <img src={game.imageUrl || '/placeholder-game.jpg'} alt={game.name} />
          {game.stock === 0 && (
            <div className="stock-badge out-of-stock">Нет в наличии</div>
          )}
          {game.stock > 0 && game.stock < 5 && (
            <div className="stock-badge low-stock">Осталось мало</div>
          )}
        </div>
        <div className="game-info">
          <h3 className="game-title">{game.name}</h3>
          
          <div className="game-meta">
            {game.minAge && (
              <div className="meta-item">
                <span className="meta-icon">👤</span>
                <span>от {game.minAge} лет</span>
              </div>
            )}
            {(game.minPlayers || game.maxPlayers) && (
              <div className="meta-item">
                <span className="meta-icon">👥</span>
                <span>
                  {game.minPlayers || '?'}
                  {game.maxPlayers && game.maxPlayers !== game.minPlayers
                    ? ` - ${game.maxPlayers}`
                    : ''}
                </span>
              </div>
            )}
            {game.difficultyLevel && (
              <div className="meta-item">
                <span className="meta-icon">⭐</span>
                <span>{game.difficultyLevel}</span>
              </div>
            )}
          </div>

          {game.publisher && (
            <div className="game-publisher">
              <span>{game.publisher}</span>
            </div>
          )}

          <div className="game-footer">
            <div className="game-price">{game.price?.toLocaleString('ru-RU')} ₽</div>
            {game.stock > 0 && !isAdmin() && (
              <button
                className="btn-add-to-cart"
                onClick={handleAddToCart}
                disabled={addingToCart}
              >
                {addingToCart ? '...' : '🛒'}
              </button>
            )}
          </div>
        </div>
      </Link>
    </div>
  );
};

export default GameCard;

