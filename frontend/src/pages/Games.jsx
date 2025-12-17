import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { gamesAPI, categoriesAPI } from '../services/api';
import GameCard from '../components/GameCard';
import './Games.css';

const Games = () => {
    const [games, setGames] = useState([]);
    const [categories, setCategories] = useState([]);
    const [loading, setLoading] = useState(true);
    const [filters, setFilters] = useState({
        search: '',
        categoryIds: [],
        minPrice: '',
        maxPrice: '',
        minAge: '',
        minPlayers: '',
        maxPlayers: '',
    });
    const [sortBy, setSortBy] = useState('name');
    const [currentPage, setCurrentPage] = useState(0);
    const [totalPages, setTotalPages] = useState(0);

    useEffect(() => {
        const fetchCategories = async () => {
            try {
                const response = await categoriesAPI.getAll();
                setCategories(response.data);
            } catch (error) {
                console.error('Ошибка загрузки категорий:', error);
            }
        };

        fetchCategories();
    }, []);

    useEffect(() => {
        const fetchGames = async () => {
            setLoading(true);
            try {
                // Проверяем, есть ли фильтры для поиска
                const hasFilters = filters.search ||
                    filters.categoryIds.length > 0 ||
                    filters.minPrice ||
                    filters.maxPrice ||
                    filters.minAge ||
                    filters.minPlayers ||
                    filters.maxPlayers;

                let response;

                // Парсим sortBy (может быть "name", "price,asc", "price,desc")
                let sortByField = 'name';
                let sortDirection = 'ASC';

                if (sortBy) {
                    const parts = sortBy.split(',');
                    sortByField = parts[0];
                    if (parts.length > 1 && parts[1].toLowerCase() === 'desc') {
                        sortDirection = 'DESC';
                    }
                }

                if (hasFilters) {
                    // Если есть фильтры, используем POST /search
                    const filterRequest = {
                        page: currentPage,
                        size: 12,
                        sortBy: sortByField,
                        sortDirection: sortDirection,
                        name: filters.search || null,
                        categoryIds: filters.categoryIds.length > 0 ? filters.categoryIds : null,
                        minPrice: filters.minPrice ? parseFloat(filters.minPrice) : null,
                        maxPrice: filters.maxPrice ? parseFloat(filters.maxPrice) : null,
                        minAge: filters.minAge ? parseInt(filters.minAge) : null,
                        maxAge: null,
                        minPlayers: filters.minPlayers ? parseInt(filters.minPlayers) : null,
                        maxPlayers: filters.maxPlayers ? parseInt(filters.maxPlayers) : null,
                        inStock: null
                    };

                    // Удаляем null значения
                    Object.keys(filterRequest).forEach(key => {
                        if (filterRequest[key] === null) {
                            delete filterRequest[key];
                        }
                    });

                    response = await gamesAPI.search(filterRequest);
                } else {
                    // Если фильтров нет, используем простой GET
                    const params = {
                        page: currentPage,
                        size: 12
                    };
                    response = await gamesAPI.getAll(params);
                }

                const data = response.data;

                console.log('Ответ от сервера (Games):', data);

                if (data && data.content) {
                    setGames(data.content);
                    setTotalPages(data.totalPages || 0);
                } else if (Array.isArray(data)) {
                    setGames(data);
                    setTotalPages(1);
                } else {
                    console.warn('Неожиданная структура ответа:', data);
                    setGames([]);
                    setTotalPages(0);
                }
            } catch (error) {
                console.error('Ошибка загрузки игр:', error);
                console.error('Детали ошибки:', error.response?.data);
                console.error('Статус:', error.response?.status);
                console.error('URL запроса:', error.config?.url);
                console.error('Параметры запроса:', error.config?.params || error.config?.data);
                setGames([]);
                setTotalPages(0);
            } finally {
                setLoading(false);
            }
        };

        fetchGames();
    }, [filters, sortBy, currentPage]);

    const handleCategoryToggle = (categoryId) => {
        setFilters((prev) => ({
            ...prev,
            categoryIds: prev.categoryIds.includes(categoryId)
                ? prev.categoryIds.filter((id) => id !== categoryId)
                : [...prev.categoryIds, categoryId],
        }));
        setCurrentPage(0);
    };

    const handleFilterChange = (field, value) => {
        setFilters((prev) => ({ ...prev, [field]: value }));
        setCurrentPage(0);
    };

    const clearFilters = () => {
        setFilters({
            search: '',
            categoryIds: [],
            minPrice: '',
            maxPrice: '',
            minAge: '',
            minPlayers: '',
            maxPlayers: '',
        });
        setCurrentPage(0);
    };

    return (
        <div className="games-page">
            <div className="container">
                <h1>Каталог игр</h1>

                <div className="games-layout">
                    <aside className="filters-sidebar">
                        <h2>Фильтры</h2>

                        <div className="filter-group">
                            <label>Поиск</label>
                            <input
                                type="text"
                                placeholder="Название игры"
                                value={filters.search}
                                onChange={(e) => handleFilterChange('search', e.target.value)}
                            />
                        </div>

                        <div className="filter-group">
                            <label>Категории</label>
                            <div className="categories-list">
                                {categories.map((category) => (
                                    <label
                                        key={category.id}
                                        className={`checkbox-label ${filters.categoryIds.includes(category.id) ? 'checked' : ''}`}
                                    >
                                        <input
                                            type="checkbox"
                                            checked={filters.categoryIds.includes(category.id)}
                                            onChange={() => handleCategoryToggle(category.id)}
                                        />
                                        <span>{category.nameRu}</span>
                                    </label>
                                ))}
                            </div>
                        </div>

                        <div className="filter-group">
                            <label>Цена, ₽</label>
                            <div className="price-range">
                                <input
                                    type="number"
                                    placeholder="От"
                                    value={filters.minPrice}
                                    onChange={(e) => handleFilterChange('minPrice', e.target.value)}
                                />
                                <span>-</span>
                                <input
                                    type="number"
                                    placeholder="До"
                                    value={filters.maxPrice}
                                    onChange={(e) => handleFilterChange('maxPrice', e.target.value)}
                                />
                            </div>
                        </div>

                        <div className="filter-group">
                            <label>Возраст</label>
                            <input
                                type="number"
                                placeholder="Минимальный возраст"
                                value={filters.minAge}
                                onChange={(e) => handleFilterChange('minAge', e.target.value)}
                            />
                        </div>

                        <div className="filter-group">
                            <label>Количество игроков</label>
                            <div className="players-range">
                                <input
                                    type="number"
                                    placeholder="От"
                                    value={filters.minPlayers}
                                    onChange={(e) => handleFilterChange('minPlayers', e.target.value)}
                                />
                                <span>-</span>
                                <input
                                    type="number"
                                    placeholder="До"
                                    value={filters.maxPlayers}
                                    onChange={(e) => handleFilterChange('maxPlayers', e.target.value)}
                                />
                            </div>
                        </div>

                        <button onClick={clearFilters} className="btn btn-secondary btn-block">
                            Сбросить фильтры
                        </button>
                    </aside>

                    <main className="games-content">
                        <div className="games-header">
                            <p className="games-count">Найдено игр: {games.length}</p>
                            <select
                                value={sortBy}
                                onChange={(e) => setSortBy(e.target.value)}
                                className="sort-select"
                            >
                                <option value="name">По названию</option>
                                <option value="price,asc">По цене: дешевле</option>
                                <option value="price,desc">По цене: дороже</option>
                            </select>
                        </div>

                        {loading ? (
                            <div className="loading">Загрузка...</div>
                        ) : games.length === 0 ? (
                            <div className="no-games">
                                <p>Игры не найдены</p>
                            </div>
                        ) : (
                            <>
                                <div className="games-grid">
                                    {games.map((game) => (
                                        <GameCard key={game.id} game={game} />
                                    ))}
                                </div>

                                {totalPages > 1 && (
                                    <div className="pagination">
                                        <button
                                            onClick={() => setCurrentPage((p) => Math.max(0, p - 1))}
                                            disabled={currentPage === 0}
                                            className="btn btn-secondary"
                                        >
                                            Назад
                                        </button>
                                        <span>
                                            Страница {currentPage + 1} из {totalPages}
                                        </span>
                                        <button
                                            onClick={() => setCurrentPage((p) => Math.min(totalPages - 1, p + 1))}
                                            disabled={currentPage >= totalPages - 1}
                                            className="btn btn-secondary"
                                        >
                                            Вперёд
                                        </button>
                                    </div>
                                )}
                            </>
                        )}
                    </main>
                </div>
            </div>
        </div>
    );
};

export default Games;
