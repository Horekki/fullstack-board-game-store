import { useState, useEffect } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { favoritesAPI } from '../services/api';
import { useAuth } from '../context/AuthContext';
import './Favorites.css';

const Favorites = () => {
  const navigate = useNavigate();
  const { isAuthenticated, isAdmin } = useAuth();
  const [favorites, setFavorites] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    // Проверяем авторизацию перед загрузкой
    if (!isAuthenticated()) {
      navigate('/login', { replace: true });
      return;
    }
    
    // Администраторы не могут просматривать избранное
    if (isAdmin()) {
      navigate('/admin', { replace: true });
      return;
    }
    
    fetchFavorites();
  }, [isAuthenticated, isAdmin, navigate]);

  const fetchFavorites = async () => {
    if (!isAuthenticated()) {
      navigate('/login');
      return;
    }
    
    try {
      const response = await favoritesAPI.get();
      const favoritesData = response.data || [];
      setFavorites(Array.isArray(favoritesData) ? favoritesData : []);
    } catch (error) {
      console.error('Ошибка загрузки избранного:', error);
      if (error.response?.status === 401) {
        navigate('/login');
      }
    } finally {
      setLoading(false);
    }
  };

  const handleRemove = async (gameId) => {
    if (!isAuthenticated()) {
      navigate('/login');
      return;
    }
    
    try {
      await favoritesAPI.remove(gameId);
      setFavorites(favorites.filter((fav) => fav.game?.id !== gameId));
    } catch (error) {
      if (error.response?.status === 401) {
        navigate('/login');
      } else {
        alert(error.response?.data?.message || 'Ошибка удаления');
      }
    }
  };

  if (loading) {
    return <div className="loading">Загрузка...</div>;
  }

  if (favorites.length === 0) {
    return (
      <div className="container">
        <h1>Избранное</h1>
        <div className="empty-favorites">
          <p>В избранном пока ничего нет</p>
          <Link to="/games" className="btn btn-primary">
            Перейти к каталогу
          </Link>
        </div>
      </div>
    );
  }

  return (
    <div className="favorites-page">
      <div className="container">
        <h1>Избранное</h1>
        <div className="favorites-grid">
          {favorites.map((fav) => (
            <div key={fav.id} className="favorite-card">
              <Link to={`/games/${fav.game?.id}`} className="favorite-image">
                <img src={fav.game?.imageUrl || '/placeholder-game.jpg'} alt={fav.game?.name} />
              </Link>
              <div className="favorite-info">
                <Link to={`/games/${fav.game?.id}`}>
                  <h3>{fav.game?.name}</h3>
                </Link>
                <p className="favorite-price">{fav.game?.price?.toLocaleString('ru-RU') || '0'} ₽</p>
                <button
                  onClick={() => handleRemove(fav.game?.id)}
                  className="btn btn-secondary btn-small"
                >
                  Удалить из избранного
                </button>
              </div>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
};

export default Favorites;

