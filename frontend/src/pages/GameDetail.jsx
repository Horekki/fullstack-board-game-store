import { useState, useEffect } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import { gamesAPI, cartAPI, favoritesAPI, reviewsAPI } from '../services/api';
import { useAuth } from '../context/AuthContext';
import './GameDetail.css';

const GameDetail = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const { user, isAuthenticated, isAdmin } = useAuth();
  const [game, setGame] = useState(null);
  const [reviews, setReviews] = useState([]);
  const [isFavorite, setIsFavorite] = useState(false);
  const [loading, setLoading] = useState(true);
  const [quantity, setQuantity] = useState(1);
  const [reviewText, setReviewText] = useState('');
  const [reviewRating, setReviewRating] = useState(5);

  useEffect(() => {
    const fetchGame = async () => {
      try {
        // Загружаем игру - она должна быть доступна всем
        const gameRes = await gamesAPI.getById(id);
        setGame(gameRes.data);
      } catch (error) {
        console.error('Ошибка загрузки игры:', error);
        // Если игра не найдена или ошибка 404, оставляем game = null
        if (error.response?.status === 404) {
          setGame(null);
        }
      } finally {
        setLoading(false);
      }
    };

    const fetchReviews = async () => {
      try {
        // Отзывы загружаем отдельно - они тоже должны быть доступны всем
        const reviewsRes = await reviewsAPI.getByGameId(id);
        // API возвращает Page объект с полем content
        let reviewsData = [];
        if (reviewsRes.data) {
          if (Array.isArray(reviewsRes.data)) {
            reviewsData = reviewsRes.data;
          } else if (reviewsRes.data.content && Array.isArray(reviewsRes.data.content)) {
            reviewsData = reviewsRes.data.content;
          } else if (reviewsRes.data.data && Array.isArray(reviewsRes.data.data)) {
            reviewsData = reviewsRes.data.data;
          }
        }
        setReviews(reviewsData);
      } catch (error) {
        console.error('Ошибка загрузки отзывов:', error);
        // Если не удалось загрузить отзывы, просто оставляем пустой массив
        setReviews([]);
      }
    };

    fetchGame();
    fetchReviews();
  }, [id]);

  useEffect(() => {
    const checkFavorite = async () => {
      if (isAuthenticated() && game) {
        try {
          const response = await favoritesAPI.isFavorite(game.id);
          setIsFavorite(response.data?.isFavorite || false);
        } catch (error) {
          // Если ошибка, значит не в избранном
          setIsFavorite(false);
        }
      }
    };

    checkFavorite();
  }, [game, isAuthenticated]);

  const handleAddToCart = async () => {
    if (!isAuthenticated()) {
      navigate('/login');
      return;
    }

    if (isAdmin()) {
      alert('Администраторы не могут добавлять товары в корзину');
      return;
    }

    try {
      await cartAPI.add({ gameId: game.id, quantity });
      alert('Товар добавлен в корзину!');
    } catch (error) {
      alert(error.response?.data?.message || 'Ошибка добавления в корзину');
    }
  };

  const handleToggleFavorite = async () => {
    if (!isAuthenticated()) {
      navigate('/login');
      return;
    }

    if (isAdmin()) {
      alert('Администраторы не могут добавлять товары в избранное');
      return;
    }

    try {
      if (isFavorite) {
        await favoritesAPI.remove(game.id);
        setIsFavorite(false);
      } else {
        await favoritesAPI.add(game.id);
        setIsFavorite(true);
      }
    } catch (error) {
      alert(error.response?.data?.message || 'Ошибка');
    }
  };

  const handleSubmitReview = async (e) => {
    e.preventDefault();
    if (!isAuthenticated()) {
      navigate('/login');
      return;
    }

    if (isAdmin()) {
      alert('Администраторы не могут оставлять отзывы');
      return;
    }

    if (!reviewText.trim()) {
      alert('Пожалуйста, введите текст отзыва');
      return;
    }

    try {
      // Проверяем данные перед отправкой
      if (!reviewRating || reviewRating < 1 || reviewRating > 5) {
        alert('Оценка должна быть от 1 до 5');
        return;
      }

      if (!reviewText.trim()) {
        alert('Пожалуйста, введите текст отзыва');
        return;
      }

      await reviewsAPI.create(game.id, {
        rating: parseInt(reviewRating),
        text: reviewText.trim(),
      });

      // Очищаем форму
      setReviewText('');
      setReviewRating(5);

      // Обновляем отзывы - правильно обрабатываем Page объект
      const response = await reviewsAPI.getByGameId(id);
      let reviewsData = [];
      if (response.data) {
        if (Array.isArray(response.data)) {
          reviewsData = response.data;
        } else if (response.data.content && Array.isArray(response.data.content)) {
          reviewsData = response.data.content;
        } else if (response.data.data && Array.isArray(response.data.data)) {
          reviewsData = response.data.data;
        }
      }
      setReviews(reviewsData);
      alert('Отзыв успешно добавлен!');
    } catch (error) {
      console.error('Ошибка создания отзыва:', error);
      let errorMessage = 'Ошибка добавления отзыва';

      if (error.response) {
        // Обрабатываем различные форматы ошибок
        if (error.response.data) {
          if (typeof error.response.data === 'string') {
            errorMessage = error.response.data;
          } else if (error.response.data.message) {
            errorMessage = error.response.data.message;
          } else if (error.response.data.error) {
            errorMessage = error.response.data.error;
          } else if (Array.isArray(error.response.data) && error.response.data.length > 0) {
            // Валидационные ошибки могут приходить как массив
            errorMessage = error.response.data[0]?.message || error.response.data[0] || errorMessage;
          }
        }
      }

      alert(errorMessage);
    }
  };

  if (loading) {
    return <div className="loading">Загрузка...</div>;
  }

  if (!game && !loading) {
    return (
      <div className="container">
        <div className="error" style={{ textAlign: 'center', padding: '2rem' }}>
          <h2>Игра не найдена</h2>
          <p>К сожалению, запрашиваемая игра не существует или была удалена.</p>
          <Link to="/games" className="btn btn-primary" style={{ marginTop: '1rem' }}>
            Вернуться к каталогу
          </Link>
        </div>
      </div>
    );
  }

  const reviewsArray = Array.isArray(reviews) ? reviews : [];
  const averageRating = reviewsArray.length > 0
    ? (reviewsArray.reduce((sum, r) => sum + r.rating, 0) / reviewsArray.length).toFixed(1)
    : 0;

  return (
    <div className="game-detail">
      <div className="container">
        <Link to="/games" className="back-link">← Назад к каталогу</Link>

        <div className="game-detail-content">
          <div className="game-image-large">
            <img src={game.imageUrl || '/placeholder-game.jpg'} alt={game.name} />
          </div>

          <div className="game-info-detail">
            <h1>{game.name}</h1>

            {averageRating > 0 && (
              <div className="rating">
                <span className="rating-value">{averageRating}</span>
                <span className="rating-stars">
                  {'★'.repeat(Math.round(averageRating))}
                  {'☆'.repeat(5 - Math.round(averageRating))}
                </span>
                <span className="rating-count">({reviewsArray.length} отзывов)</span>
              </div>
            )}

            <p className="game-price-large">{game.price.toLocaleString('ru-RU')} ₽</p>

            <div className="game-specs">
              <div className="spec-item">
                <span className="spec-label">Издатель:</span>
                <span>{game.publisher || 'Не указан'}</span>
              </div>
              <div className="spec-item">
                <span className="spec-label">Возраст:</span>
                <span>от {game.minAge || '?'} лет</span>
              </div>
              <div className="spec-item">
                <span className="spec-label">Игроки:</span>
                <span>
                  {game.minPlayers || '?'}
                  {game.maxPlayers && game.maxPlayers !== game.minPlayers
                    ? ` - ${game.maxPlayers}`
                    : ''}
                </span>
              </div>
              <div className="spec-item">
                <span className="spec-label">Сложность:</span>
                <span>{game.difficultyLevel || 'Не указана'}</span>
              </div>
              <div className="spec-item">
                <span className="spec-label">На складе:</span>
                <span className={game.stock > 0 ? 'in-stock' : 'out-of-stock'}>
                  {game.stock > 0 ? `${game.stock} шт.` : 'Нет в наличии'}
                </span>
              </div>
            </div>

            {game.categories && game.categories.length > 0 && (
              <div className="game-categories">
                {game.categories.map((cat) => (
                  <span key={cat.id} className="category-tag">
                    {cat.nameRu}
                  </span>
                ))}
              </div>
            )}

            {game.description && (
              <div className="game-description">
                <h3>Описание</h3>
                <p>{game.description}</p>
              </div>
            )}

            {game.stock > 0 && !isAdmin() && (
              <div className="purchase-section">
                <div className="quantity-selector">
                  <label>Количество:</label>
                  <input
                    type="number"
                    min="1"
                    max={game.stock}
                    value={quantity}
                    onChange={(e) => setQuantity(Math.max(1, Math.min(game.stock, parseInt(e.target.value) || 1)))}
                  />
                </div>
                <div className="action-buttons">
                  <button
                    onClick={handleAddToCart}
                    className="btn btn-primary btn-large"
                  >
                    Добавить в корзину
                  </button>
                  <button
                    onClick={handleToggleFavorite}
                    className={`btn ${isFavorite ? 'btn-favorite-active' : 'btn-secondary'}`}
                  >
                    {isFavorite ? '★ В избранном' : '☆ В избранное'}
                  </button>
                </div>
              </div>
            )}
          </div>
        </div>

        {/* Отзывы */}
        <section className="reviews-section">
          <h2>Отзывы ({reviewsArray.length})</h2>

          {isAuthenticated() && !isAdmin() && (
            <form onSubmit={handleSubmitReview} className="review-form">
              <h3>Оставить отзыв</h3>
              <div className="review-rating">
                <label>Оценка:</label>
                <select
                  value={reviewRating}
                  onChange={(e) => setReviewRating(parseInt(e.target.value))}
                >
                  <option value={1}>1 звезда</option>
                  <option value={2}>2 звезды</option>
                  <option value={3}>3 звезды</option>
                  <option value={4}>4 звезды</option>
                  <option value={5}>5 звёзд</option>
                </select>
              </div>
              <textarea
                placeholder="Ваш отзыв..."
                value={reviewText}
                onChange={(e) => setReviewText(e.target.value)}
                rows="4"
                required
              />
              <button type="submit" className="btn btn-primary">
                Отправить отзыв
              </button>
            </form>
          )}

          <div className="reviews-list">
            {!reviewsArray || reviewsArray.length === 0 ? (
              <p className="no-reviews">Пока нет отзывов</p>
            ) : (
              reviewsArray.map((review) => (
                <div key={review.id} className="review-item">
                  <div className="review-header">
                    <span className="review-author">{review.user?.username || 'Пользователь'}</span>
                    <span className="review-rating">
                      {'★'.repeat(review.rating)}{'☆'.repeat(5 - review.rating)}
                    </span>
                  </div>
                  {review.text && <p className="review-text">{review.text}</p>}
                  <span className="review-date">
                    {new Date(review.createdAt).toLocaleDateString('ru-RU')}
                  </span>
                </div>
              ))
            )}
          </div>
        </section>
      </div>
    </div>
  );
};

export default GameDetail;

