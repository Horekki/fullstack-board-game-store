import { useState, useEffect } from 'react';
import { adminAPI, gamesAPI, categoriesAPI, reviewsAPI } from '../services/api';
import './Admin.css';

const Admin = () => {
  const [activeTab, setActiveTab] = useState('users');
  const [users, setUsers] = useState([]);
  const [orders, setOrders] = useState([]);
  const [games, setGames] = useState([]);
  const [categories, setCategories] = useState([]);
  const [allReviews, setAllReviews] = useState([]);
  const [analytics, setAnalytics] = useState({
    sales: [],
    reviews: [],
    payments: []
  });
  const [loading, setLoading] = useState(false);
  const [currentPage, setCurrentPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  
  // Состояния для форм
  const [editingGame, setEditingGame] = useState(null);
  const [editingCategory, setEditingCategory] = useState(null);
  const [gameForm, setGameForm] = useState({
    name: '',
    description: '',
    imageUrl: '',
    price: '',
    stock: '',
    minAge: '',
    minPlayers: '',
    maxPlayers: '',
    publisher: '',
    difficultyLevel: '',
    categoryIds: []
  });
  const [categoryForm, setCategoryForm] = useState({ nameRu: '' });

  // Загружаем категории один раз при монтировании (нужны для формы игры)
  useEffect(() => {
    const loadCategories = async () => {
      try {
        const response = await categoriesAPI.getAll();
        setCategories(response.data || []);
      } catch (error) {
        console.error('Ошибка загрузки категорий:', error);
      }
    };
    loadCategories();
  }, []);

  useEffect(() => {
    if (activeTab === 'users') {
      fetchUsers();
    } else if (activeTab === 'orders') {
      fetchOrders();
    } else if (activeTab === 'analytics') {
      fetchAnalytics();
    } else if (activeTab === 'games') {
      fetchGames();
    } else if (activeTab === 'categories') {
      fetchCategories();
    } else if (activeTab === 'reviews') {
      fetchAllReviews();
    }
  }, [activeTab, currentPage]);

  const fetchUsers = async () => {
    setLoading(true);
    try {
      const response = await adminAPI.getAllUsers({ page: currentPage, size: 10 });
      const data = response.data;
      setUsers(data.content || []);
      setTotalPages(data.totalPages || 0);
    } catch (error) {
      console.error('Ошибка загрузки пользователей:', error);
      alert('Ошибка загрузки пользователей');
    } finally {
      setLoading(false);
    }
  };

  const fetchOrders = async () => {
    setLoading(true);
    try {
      const response = await adminAPI.getAllOrders({ page: currentPage, size: 10 });
      const data = response.data;
      setOrders(data.content || []);
      setTotalPages(data.totalPages || 0);
    } catch (error) {
      console.error('Ошибка загрузки заказов:', error);
      alert('Ошибка загрузки заказов');
    } finally {
      setLoading(false);
    }
  };

  const fetchAnalytics = async () => {
    setLoading(true);
    try {
      const [salesRes, reviewsRes, paymentsRes] = await Promise.all([
        adminAPI.getSalesAnalytics(),
        adminAPI.getReviewAnalytics(),
        adminAPI.getPaymentAnalytics(),
      ]);
      setAnalytics({
        sales: salesRes.data || [],
        reviews: reviewsRes.data || [],
        payments: paymentsRes.data || []
      });
    } catch (error) {
      console.error('Ошибка загрузки аналитики:', error);
      alert('Ошибка загрузки аналитики');
    } finally {
      setLoading(false);
    }
  };

  const handleToggleBlock = async (userId, isBlocked) => {
    try {
      await adminAPI.toggleUserBlock(userId, !isBlocked);
      fetchUsers();
    } catch (error) {
      alert(error.response?.data?.message || 'Ошибка изменения статуса');
    }
  };

  const handleUpdateRole = async (userId, newRole) => {
    try {
      await adminAPI.updateUserRole(userId, { role: newRole });
      fetchUsers();
    } catch (error) {
      alert(error.response?.data?.message || 'Ошибка обновления роли');
    }
  };

  const handleUpdateOrderStatus = async (orderId, newStatus) => {
    try {
      await adminAPI.updateOrderStatus(orderId, { status: newStatus });
      fetchOrders();
    } catch (error) {
      alert(error.response?.data?.message || 'Ошибка обновления статуса');
    }
  };

  // Работа с играми
  const fetchGames = async () => {
    setLoading(true);
    try {
      const response = await gamesAPI.getAll({ page: currentPage, size: 10 });
      const data = response.data;
      setGames(data.content || []);
      setTotalPages(data.totalPages || 0);
    } catch (error) {
      console.error('Ошибка загрузки игр:', error);
      alert('Ошибка загрузки игр');
    } finally {
      setLoading(false);
    }
  };

  const handleCreateGame = async (e) => {
    e.preventDefault();
    try {
      const gameData = {
        ...gameForm,
        price: parseFloat(gameForm.price),
        stock: parseInt(gameForm.stock),
        minAge: gameForm.minAge ? parseInt(gameForm.minAge) : null,
        minPlayers: gameForm.minPlayers ? parseInt(gameForm.minPlayers) : null,
        maxPlayers: gameForm.maxPlayers ? parseInt(gameForm.maxPlayers) : null,
        categoryIds: gameForm.categoryIds || []
      };
      await gamesAPI.create(gameData);
      alert('Игра создана!');
      setGameForm({
        name: '', description: '', imageUrl: '', price: '', stock: '',
        minAge: '', minPlayers: '', maxPlayers: '', publisher: '',
        difficultyLevel: '', categoryIds: []
      });
      fetchGames();
    } catch (error) {
      alert(error.response?.data?.message || 'Ошибка создания игры');
    }
  };

  const handleUpdateGame = async (e) => {
    e.preventDefault();
    try {
      const gameData = {
        ...gameForm,
        price: parseFloat(gameForm.price),
        stock: parseInt(gameForm.stock),
        minAge: gameForm.minAge ? parseInt(gameForm.minAge) : null,
        minPlayers: gameForm.minPlayers ? parseInt(gameForm.minPlayers) : null,
        maxPlayers: gameForm.maxPlayers ? parseInt(gameForm.maxPlayers) : null,
        categoryIds: gameForm.categoryIds || []
      };
      await gamesAPI.update(editingGame.id, gameData);
      alert('Игра обновлена!');
      setEditingGame(null);
      setGameForm({
        name: '', description: '', imageUrl: '', price: '', stock: '',
        minAge: '', minPlayers: '', maxPlayers: '', publisher: '',
        difficultyLevel: '', categoryIds: []
      });
      fetchGames();
    } catch (error) {
      alert(error.response?.data?.message || 'Ошибка обновления игры');
    }
  };

  const handleDeleteGame = async (id) => {
    if (!confirm('Вы уверены, что хотите удалить эту игру?')) return;
    try {
      await gamesAPI.delete(id);
      alert('Игра удалена!');
      fetchGames();
    } catch (error) {
      alert(error.response?.data?.message || 'Ошибка удаления игры');
    }
  };

  const startEditGame = (game) => {
    setEditingGame(game);
    setGameForm({
      name: game.name,
      description: game.description || '',
      imageUrl: game.imageUrl || '',
      price: game.price.toString(),
      stock: game.stock.toString(),
      minAge: game.minAge?.toString() || '',
      minPlayers: game.minPlayers?.toString() || '',
      maxPlayers: game.maxPlayers?.toString() || '',
      publisher: game.publisher || '',
      difficultyLevel: game.difficultyLevel || '',
      categoryIds: game.categories?.map(c => c.id) || []
    });
  };

  // Работа с категориями
  const fetchCategories = async () => {
    setLoading(true);
    try {
      const response = await categoriesAPI.getAll();
      const categoriesData = response.data || [];
      setCategories(categoriesData);
      setTotalPages(0);
    } catch (error) {
      console.error('Ошибка загрузки категорий:', error);
      alert('Ошибка загрузки категорий');
    } finally {
      setLoading(false);
    }
  };

  const handleCreateCategory = async (e) => {
    e.preventDefault();
    try {
      await categoriesAPI.create(categoryForm);
      alert('Категория создана!');
      setCategoryForm({ nameRu: '' });
      // Обновляем список категорий для всех вкладок
      const response = await categoriesAPI.getAll();
      setCategories(response.data || []);
    } catch (error) {
      alert(error.response?.data?.message || 'Ошибка создания категории');
    }
  };

  const handleUpdateCategory = async (e) => {
    e.preventDefault();
    try {
      await categoriesAPI.update(editingCategory.id, categoryForm);
      alert('Категория обновлена!');
      setEditingCategory(null);
      setCategoryForm({ nameRu: '' });
      // Обновляем список категорий для всех вкладок
      const response = await categoriesAPI.getAll();
      setCategories(response.data || []);
    } catch (error) {
      alert(error.response?.data?.message || 'Ошибка обновления категории');
    }
  };

  const handleDeleteCategory = async (id) => {
    if (!confirm('Вы уверены, что хотите удалить эту категорию?')) return;
    try {
      await categoriesAPI.delete(id);
      alert('Категория удалена!');
      // Обновляем список категорий для всех вкладок
      const response = await categoriesAPI.getAll();
      setCategories(response.data || []);
    } catch (error) {
      alert(error.response?.data?.message || 'Ошибка удаления категории');
    }
  };

  const startEditCategory = (category) => {
    setEditingCategory(category);
    setCategoryForm({ nameRu: category.nameRu });
  };

  // Работа с отзывами - собираем отзывы со всех игр
  const fetchAllReviews = async () => {
    setLoading(true);
    try {
      // Получаем все игры
      const gamesRes = await gamesAPI.getAll({ page: 0, size: 1000 });
      const allGames = gamesRes.data?.content || gamesRes.data || [];
      
      // Для каждой игры получаем отзывы
      const reviewsPromises = allGames.map(game => 
        reviewsAPI.getByGameId(game.id).catch(() => ({ data: { content: [] } }))
      );
      const reviewsResponses = await Promise.all(reviewsPromises);
      
      // Собираем все отзывы в один массив с информацией об игре
      const allReviewsData = [];
      reviewsResponses.forEach((response, index) => {
        const reviews = response.data?.content || response.data || [];
        reviews.forEach(review => {
          allReviewsData.push({
            ...review,
            gameName: allGames[index]?.name || 'Неизвестная игра'
          });
        });
      });
      
      setAllReviews(allReviewsData);
      setTotalPages(0);
    } catch (error) {
      console.error('Ошибка загрузки отзывов:', error);
      alert('Ошибка загрузки отзывов');
    } finally {
      setLoading(false);
    }
  };

  const handleDeleteReview = async (id) => {
    if (!confirm('Вы уверены, что хотите удалить этот отзыв?')) return;
    try {
      await reviewsAPI.delete(id);
      alert('Отзыв удалён!');
      fetchAllReviews();
    } catch (error) {
      alert(error.response?.data?.message || 'Ошибка удаления отзыва');
    }
  };

  return (
    <div className="admin-page">
      <div className="container">
        <h1>Админ-панель</h1>
        
        <div className="admin-tabs">
          <button
            className={`tab-button ${activeTab === 'users' ? 'active' : ''}`}
            onClick={() => { setActiveTab('users'); setCurrentPage(0); }}
          >
            Пользователи
          </button>
          <button
            className={`tab-button ${activeTab === 'orders' ? 'active' : ''}`}
            onClick={() => { setActiveTab('orders'); setCurrentPage(0); }}
          >
            Заказы
          </button>
          <button
            className={`tab-button ${activeTab === 'games' ? 'active' : ''}`}
            onClick={() => { setActiveTab('games'); setCurrentPage(0); }}
          >
            Игры
          </button>
          <button
            className={`tab-button ${activeTab === 'categories' ? 'active' : ''}`}
            onClick={() => { setActiveTab('categories'); setCurrentPage(0); }}
          >
            Категории
          </button>
          <button
            className={`tab-button ${activeTab === 'reviews' ? 'active' : ''}`}
            onClick={() => { setActiveTab('reviews'); setCurrentPage(0); }}
          >
            Отзывы
          </button>
          <button
            className={`tab-button ${activeTab === 'analytics' ? 'active' : ''}`}
            onClick={() => { setActiveTab('analytics'); setCurrentPage(0); }}
          >
            Аналитика
          </button>
        </div>

        {loading && <div className="loading">Загрузка...</div>}

        {activeTab === 'users' && (
          <div className="admin-section">
            <h2>Управление пользователями</h2>
            <table className="admin-table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Email</th>
                  <th>Имя</th>
                  <th>Роль</th>
                  <th>Статус</th>
                  <th>Действия</th>
                </tr>
              </thead>
              <tbody>
                {users.map((user) => (
                  <tr key={user.id}>
                    <td>{user.id}</td>
                    <td>{user.email}</td>
                    <td>{user.username}</td>
                    <td>
                      <select
                        value={user.role}
                        onChange={(e) => handleUpdateRole(user.id, e.target.value)}
                      >
                        <option value="Пользователь">Пользователь</option>
                        <option value="Администратор">Администратор</option>
                      </select>
                    </td>
                    <td>
                      <span className={`status-badge ${user.isBlocked ? 'blocked' : 'active'}`}>
                        {user.isBlocked ? 'Заблокирован' : 'Активен'}
                      </span>
                    </td>
                    <td>
                      {user.role !== 'Администратор' && (
                        <button
                          onClick={() => handleToggleBlock(user.id, user.isBlocked)}
                          className={`btn btn-small ${user.isBlocked ? 'btn-primary' : 'btn-danger'}`}
                        >
                          {user.isBlocked ? 'Разблокировать' : 'Заблокировать'}
                        </button>
                      )}
                      {user.role === 'Администратор' && (
                        <span style={{ color: '#666', fontSize: '0.9em' }}>Недоступно</span>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
            {totalPages > 1 && (
              <div className="pagination">
                <button
                  onClick={() => setCurrentPage(p => Math.max(0, p - 1))}
                  disabled={currentPage === 0}
                >
                  Предыдущая
                </button>
                <span>Страница {currentPage + 1} из {totalPages}</span>
                <button
                  onClick={() => setCurrentPage(p => Math.min(totalPages - 1, p + 1))}
                  disabled={currentPage >= totalPages - 1}
                >
                  Следующая
                </button>
              </div>
            )}
          </div>
        )}

        {activeTab === 'orders' && (
          <div className="admin-section">
            <h2>Управление заказами</h2>
            <div className="orders-list">
              {orders.map((order) => (
                <div key={order.id} className="order-card-admin">
                  <div className="order-header-admin">
                    <div>
                      <h3>Заказ №{order.id}</h3>
                      <p>Пользователь: {order.user?.username || order.user?.email}</p>
                      <p>Дата: {new Date(order.createdAt).toLocaleString('ru-RU')}</p>
                    </div>
                    <div>
                      <select
                        value={order.status}
                        onChange={(e) => handleUpdateOrderStatus(order.id, e.target.value)}
                        className="status-select"
                      >
                        <option value="В обработке">В обработке</option>
                        <option value="Доставляется">Доставляется</option>
                        <option value="Готов">Готов</option>
                        <option value="Получен">Получен</option>
                        <option value="Отменен">Отменен</option>
                      </select>
                      <p className="payment-status">Оплата: {order.paymentStatus}</p>
                    </div>
                  </div>
                  <div className="order-items-admin">
                    {order.orderItems?.map((item) => (
                      <div key={item.id} className="order-item-admin">
                        <span>{item.game?.name}</span>
                        <span>×{item.quantity}</span>
                        <span>{item.totalPrice?.toLocaleString('ru-RU')} ₽</span>
                      </div>
                    ))}
                  </div>
                  <div className="order-total-admin">
                    <strong>Итого: {order.totalAmount?.toLocaleString('ru-RU')} ₽</strong>
                    {order.pickupPoint && (
                      <p>Пункт выдачи: {order.pickupPoint.name}</p>
                    )}
                    {order.pickupCode && (
                      <p style={{ marginTop: '0.5rem' }}>
                        <strong>Код получения: </strong>
                        <span style={{ 
                          fontSize: '1.1rem', 
                          fontWeight: 'bold', 
                          color: '#007bff',
                          letterSpacing: '0.1em',
                          fontFamily: 'monospace'
                        }}>{order.pickupCode}</span>
                      </p>
                    )}
                  </div>
                </div>
              ))}
            </div>
            {totalPages > 1 && (
              <div className="pagination">
                <button
                  onClick={() => setCurrentPage(p => Math.max(0, p - 1))}
                  disabled={currentPage === 0}
                >
                  Предыдущая
                </button>
                <span>Страница {currentPage + 1} из {totalPages}</span>
                <button
                  onClick={() => setCurrentPage(p => Math.min(totalPages - 1, p + 1))}
                  disabled={currentPage >= totalPages - 1}
                >
                  Следующая
                </button>
              </div>
            )}
          </div>
        )}

        {activeTab === 'analytics' && (
          <div className="admin-section">
            <h2>Аналитика</h2>
            
            <div className="analytics-section">
              <h3>Топ игр по продажам</h3>
              <table className="admin-table">
                <thead>
                  <tr>
                    <th>Игра</th>
                    <th>Продано</th>
                    <th>Выручка</th>
                  </tr>
                </thead>
                <tbody>
                  {analytics.sales.map((item, index) => (
                    <tr key={index}>
                      <td>{item.gameName}</td>
                      <td>{item.totalSold || 0}</td>
                      <td>{item.totalRevenue?.toLocaleString('ru-RU') || '0'} ₽</td>
                    </tr>
                  ))}
                  {analytics.sales.length === 0 && (
                    <tr>
                      <td colSpan="3">Нет данных</td>
                    </tr>
                  )}
                </tbody>
              </table>
            </div>

            <div className="analytics-section">
              <h3>Топ игр по отзывам</h3>
              <table className="admin-table">
                <thead>
                  <tr>
                    <th>Игра</th>
                    <th>Количество отзывов</th>
                    <th>Средний рейтинг</th>
                  </tr>
                </thead>
                <tbody>
                  {analytics.reviews.map((item, index) => (
                    <tr key={index}>
                      <td>{item.gameName}</td>
                      <td>{item.reviewCount}</td>
                      <td>{item.averageRating?.toFixed(1) || '0.0'}</td>
                    </tr>
                  ))}
                  {analytics.reviews.length === 0 && (
                    <tr>
                      <td colSpan="3">Нет данных</td>
                    </tr>
                  )}
                </tbody>
              </table>
            </div>

            <div className="analytics-section">
              <h3>Статистика оплаты</h3>
              <table className="admin-table">
                <thead>
                  <tr>
                    <th>Способ оплаты</th>
                    <th>Количество заказов</th>
                    <th>Процент</th>
                  </tr>
                </thead>
                <tbody>
                  {analytics.payments.map((item, index) => (
                    <tr key={index}>
                      <td>{item.paymentMethod}</td>
                      <td>{item.orderCount || 0}</td>
                      <td>{item.percentage ? `${item.percentage.toFixed(1)}%` : '0%'}</td>
                    </tr>
                  ))}
                  {analytics.payments.length === 0 && (
                    <tr>
                      <td colSpan="3">Нет данных</td>
                    </tr>
                  )}
                </tbody>
              </table>
            </div>
          </div>
        )}

        {activeTab === 'games' && (
          <div className="admin-section">
            <h2>Управление играми</h2>
            
            {!editingGame ? (
              <>
                <button
                  onClick={() => {
                    setEditingGame(null);
                    setGameForm({
                      name: '', description: '', imageUrl: '', price: '', stock: '',
                      minAge: '', minPlayers: '', maxPlayers: '', publisher: '',
                      difficultyLevel: '', categoryIds: []
                    });
                  }}
                  className="btn btn-primary"
                  style={{ marginBottom: '20px' }}
                >
                  + Добавить игру
                </button>
                
                <table className="admin-table">
                  <thead>
                    <tr>
                      <th>ID</th>
                      <th>Название</th>
                      <th>Цена</th>
                      <th>На складе</th>
                      <th>Действия</th>
                    </tr>
                  </thead>
                  <tbody>
                    {games.map((game) => (
                      <tr key={game.id}>
                        <td>{game.id}</td>
                        <td>{game.name}</td>
                        <td>{game.price?.toLocaleString('ru-RU')} ₽</td>
                        <td>{game.stock || 0} шт.</td>
                        <td>
                          <button
                            onClick={() => startEditGame(game)}
                            className="btn btn-small btn-primary"
                            style={{ marginRight: '5px' }}
                          >
                            Редактировать
                          </button>
                          <button
                            onClick={() => handleDeleteGame(game.id)}
                            className="btn btn-small btn-danger"
                          >
                            Удалить
                          </button>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </>
            ) : (
              <form onSubmit={editingGame ? handleUpdateGame : handleCreateGame} className="admin-form">
                <h3>{editingGame ? 'Редактировать игру' : 'Добавить игру'}</h3>
                
                <div className="form-row">
                  <div className="form-group">
                    <label>Название *</label>
                    <input
                      type="text"
                      value={gameForm.name}
                      onChange={(e) => setGameForm({ ...gameForm, name: e.target.value })}
                      required
                    />
                  </div>
                  <div className="form-group">
                    <label>Цена *</label>
                    <input
                      type="number"
                      step="0.01"
                      value={gameForm.price}
                      onChange={(e) => setGameForm({ ...gameForm, price: e.target.value })}
                      required
                    />
                  </div>
                </div>
                
                <div className="form-group">
                  <label>Описание *</label>
                  <textarea
                    value={gameForm.description}
                    onChange={(e) => setGameForm({ ...gameForm, description: e.target.value })}
                    rows="3"
                    required
                  />
                </div>
                
                <div className="form-group">
                  <label>URL изображения</label>
                  <input
                    type="url"
                    value={gameForm.imageUrl}
                    onChange={(e) => setGameForm({ ...gameForm, imageUrl: e.target.value })}
                  />
                </div>
                
                <div className="form-row">
                  <div className="form-group">
                    <label>На складе *</label>
                    <input
                      type="number"
                      value={gameForm.stock}
                      onChange={(e) => setGameForm({ ...gameForm, stock: e.target.value })}
                      required
                    />
                  </div>
                  <div className="form-group">
                    <label>Издатель *</label>
                    <input
                      type="text"
                      value={gameForm.publisher}
                      onChange={(e) => setGameForm({ ...gameForm, publisher: e.target.value })}
                      required
                    />
                  </div>
                </div>
                
                <div className="form-row">
                  <div className="form-group">
                    <label>Мин. возраст</label>
                    <input
                      type="number"
                      value={gameForm.minAge}
                      onChange={(e) => setGameForm({ ...gameForm, minAge: e.target.value })}
                    />
                  </div>
                  <div className="form-group">
                    <label>Мин. игроков</label>
                    <input
                      type="number"
                      value={gameForm.minPlayers}
                      onChange={(e) => setGameForm({ ...gameForm, minPlayers: e.target.value })}
                    />
                  </div>
                  <div className="form-group">
                    <label>Макс. игроков</label>
                    <input
                      type="number"
                      value={gameForm.maxPlayers}
                      onChange={(e) => setGameForm({ ...gameForm, maxPlayers: e.target.value })}
                    />
                  </div>
                </div>
                
                <div className="form-group">
                  <label>Категории</label>
                  <div className="categories-checkboxes" style={{ display: 'flex', flexDirection: 'column', gap: '0.5rem', maxHeight: '200px', overflowY: 'auto', padding: '0.5rem', border: '1px solid var(--border-color, #e0e0e0)', borderRadius: '4px' }}>
                    {categories.map((category) => (
                      <label key={category.id} style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', cursor: 'pointer' }}>
                        <input
                          type="checkbox"
                          checked={gameForm.categoryIds.includes(category.id)}
                          onChange={(e) => {
                            if (e.target.checked) {
                              setGameForm({
                                ...gameForm,
                                categoryIds: [...gameForm.categoryIds, category.id]
                              });
                            } else {
                              setGameForm({
                                ...gameForm,
                                categoryIds: gameForm.categoryIds.filter(id => id !== category.id)
                              });
                            }
                          }}
                        />
                        <span>{category.nameRu}</span>
                      </label>
                    ))}
                    {categories.length === 0 && (
                      <span style={{ color: 'var(--text-secondary, #666)', fontStyle: 'italic' }}>
                        Категории не найдены. Создайте категории во вкладке "Категории".
                      </span>
                    )}
                  </div>
                </div>
                
                <div className="form-group">
                  <label>Уровень сложности *</label>
                  <select
                    value={gameForm.difficultyLevel}
                    onChange={(e) => setGameForm({ ...gameForm, difficultyLevel: e.target.value })}
                    required
                  >
                    <option value="">Выберите...</option>
                    <option value="Легкая">Легкая</option>
                    <option value="Средняя">Средняя</option>
                    <option value="Сложная">Сложная</option>
                  </select>
                </div>
                
                <div className="form-actions">
                  <button type="submit" className="btn btn-primary">
                    {editingGame ? 'Сохранить' : 'Создать'}
                  </button>
                  <button
                    type="button"
                    onClick={() => {
                      setEditingGame(null);
                      setGameForm({
                        name: '', description: '', imageUrl: '', price: '', stock: '',
                        minAge: '', minPlayers: '', maxPlayers: '', publisher: '',
                        difficultyLevel: '', categoryIds: []
                      });
                    }}
                    className="btn btn-secondary"
                  >
                    Отмена
                  </button>
                </div>
              </form>
            )}
            
            {totalPages > 1 && (
              <div className="pagination">
                <button
                  onClick={() => setCurrentPage(p => Math.max(0, p - 1))}
                  disabled={currentPage === 0}
                >
                  Предыдущая
                </button>
                <span>Страница {currentPage + 1} из {totalPages}</span>
                <button
                  onClick={() => setCurrentPage(p => Math.min(totalPages - 1, p + 1))}
                  disabled={currentPage >= totalPages - 1}
                >
                  Следующая
                </button>
              </div>
            )}
          </div>
        )}

        {activeTab === 'categories' && (
          <div className="admin-section">
            <h2>Управление категориями</h2>
            
            {!editingCategory ? (
              <>
                <button
                  onClick={() => {
                    setEditingCategory(null);
                    setCategoryForm({ nameRu: '' });
                  }}
                  className="btn btn-primary"
                  style={{ marginBottom: '20px' }}
                >
                  + Добавить категорию
                </button>
                
                <table className="admin-table">
                  <thead>
                    <tr>
                      <th>ID</th>
                      <th>Название</th>
                      <th>Действия</th>
                    </tr>
                  </thead>
                  <tbody>
                    {categories.map((category) => (
                      <tr key={category.id}>
                        <td>{category.id}</td>
                        <td>{category.nameRu}</td>
                        <td>
                          <button
                            onClick={() => startEditCategory(category)}
                            className="btn btn-small btn-primary"
                            style={{ marginRight: '5px' }}
                          >
                            Редактировать
                          </button>
                          <button
                            onClick={() => handleDeleteCategory(category.id)}
                            className="btn btn-small btn-danger"
                          >
                            Удалить
                          </button>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </>
            ) : (
              <form onSubmit={editingCategory ? handleUpdateCategory : handleCreateCategory} className="admin-form">
                <h3>{editingCategory ? 'Редактировать категорию' : 'Добавить категорию'}</h3>
                
                <div className="form-group">
                  <label>Название *</label>
                  <input
                    type="text"
                    value={categoryForm.nameRu}
                    onChange={(e) => setCategoryForm({ nameRu: e.target.value })}
                    required
                  />
                </div>
                
                <div className="form-actions">
                  <button type="submit" className="btn btn-primary">
                    {editingCategory ? 'Сохранить' : 'Создать'}
                  </button>
                  <button
                    type="button"
                    onClick={() => {
                      setEditingCategory(null);
                      setCategoryForm({ nameRu: '' });
                    }}
                    className="btn btn-secondary"
                  >
                    Отмена
                  </button>
                </div>
              </form>
            )}
          </div>
        )}

        {activeTab === 'reviews' && (
          <div className="admin-section">
            <h2>Управление отзывами</h2>
            
            <table className="admin-table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Игра</th>
                  <th>Пользователь</th>
                  <th>Оценка</th>
                  <th>Текст</th>
                  <th>Дата</th>
                  <th>Действия</th>
                </tr>
              </thead>
              <tbody>
                {allReviews.map((review) => (
                  <tr key={review.id}>
                    <td>{review.id}</td>
                    <td>{review.gameName}</td>
                    <td>{review.user?.username || review.user?.email || 'Неизвестно'}</td>
                    <td>
                      <span className="review-rating">
                        {'★'.repeat(review.rating)}{'☆'.repeat(5 - review.rating)}
                      </span>
                    </td>
                    <td style={{ maxWidth: '300px', overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
                      {review.text || '-'}
                    </td>
                    <td>{new Date(review.createdAt).toLocaleDateString('ru-RU')}</td>
                    <td>
                      <button
                        onClick={() => handleDeleteReview(review.id)}
                        className="btn btn-small btn-danger"
                      >
                        Удалить
                      </button>
                    </td>
                  </tr>
                ))}
                {allReviews.length === 0 && !loading && (
                  <tr>
                    <td colSpan="7">Нет отзывов</td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
};

export default Admin;