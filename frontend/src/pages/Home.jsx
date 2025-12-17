import { Link } from 'react-router-dom';
import { useEffect, useState } from 'react';
import { gamesAPI } from '../services/api';
import GameCard from '../components/GameCard';
import './Home.css';

const Home = () => {
  const [featuredGames, setFeaturedGames] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchGames = async () => {
      try {
        const response = await gamesAPI.getAll({ page: 0, size: 5 });
        console.log('Ответ от сервера:', response.data);

        // Проверяем структуру ответа
        if (response.data && response.data.content) {
          // Если это Page объект (Spring Data)
          setFeaturedGames(response.data.content);
        } else if (Array.isArray(response.data)) {
          // Если это просто массив
          setFeaturedGames(response.data);
        } else {
          console.warn('Неожиданная структура ответа:', response.data);
          setFeaturedGames([]);
        }
      } catch (error) {
        console.error('Ошибка загрузки игр:', error);
        console.error('Детали ошибки:', error.response?.data);
        console.error('Статус:', error.response?.status);
        setFeaturedGames([]);
      } finally {
        setLoading(false);
      }
    };

    fetchGames();
  }, []);

  return (
    <div className="home">
      {/* Hero секция */}
      <section className="hero">
        <div className="container">
          <div className="hero-content">
            <h1>Добро пожаловать в мир настольных игр!</h1>
            <p className="hero-subtitle">
              Откройте для себя увлекательные игры для всей семьи
            </p>
            <Link to="/games" className="btn btn-primary btn-large">
              Смотреть каталог
            </Link>
          </div>
        </div>
      </section>

      {/* Популярные игры */}
      <section className="featured-section">
        <div className="container">
          <h2>Популярные игры</h2>
          {loading ? (
            <div className="loading">Загрузка...</div>
          ) : (
            <div className="games-grid">
              {featuredGames.map((game) => (
                <GameCard key={game.id} game={game} />
              ))}
            </div>
          )}
          <div className="section-footer">
            <Link to="/games" className="btn btn-secondary">
              Показать все игры
            </Link>
          </div>
        </div>
      </section>
    </div>
  );
};

export default Home;

