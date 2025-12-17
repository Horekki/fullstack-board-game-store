import { useState, useEffect } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { cartAPI } from '../services/api';
import { useAuth } from '../context/AuthContext';
import './Cart.css';

const Cart = () => {
  const navigate = useNavigate();
  const { isAuthenticated, isAdmin } = useAuth();
  const [cart, setCart] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    // Проверяем авторизацию перед загрузкой
    if (!isAuthenticated()) {
      navigate('/login', { replace: true });
      return;
    }
    
    // Администраторы не могут просматривать корзину
    if (isAdmin()) {
      navigate('/admin', { replace: true });
      return;
    }
    
    fetchCart();
  }, [isAuthenticated, isAdmin, navigate]);

  const fetchCart = async () => {
    if (!isAuthenticated()) {
      navigate('/login');
      return;
    }
    
    try {
      const response = await cartAPI.get();
      const items = response.data || [];
      
      // Формируем объект корзины с вычисленными полями
      const totalItems = items.reduce((sum, item) => sum + item.quantity, 0);
      const totalAmount = items.reduce((sum, item) => {
        const itemTotal = parseFloat(item.totalPrice) || (parseFloat(item.game?.price) * item.quantity);
        return sum + itemTotal;
      }, 0);
      
      setCart({
        items,
        totalItems,
        totalAmount
      });
    } catch (error) {
      console.error('Ошибка загрузки корзины:', error);
      if (error.response?.status === 401) {
        navigate('/login');
      }
    } finally {
      setLoading(false);
    }
  };

  const handleUpdateQuantity = async (itemId, newQuantity) => {
    if (newQuantity < 1) return;
    
    if (!isAuthenticated()) {
      navigate('/login');
      return;
    }
    
    try {
      await cartAPI.update(itemId, newQuantity);
      fetchCart();
    } catch (error) {
      if (error.response?.status === 401) {
        navigate('/login');
      } else {
        alert(error.response?.data?.message || 'Ошибка обновления');
      }
    }
  };

  const handleRemove = async (itemId) => {
    if (!isAuthenticated()) {
      navigate('/login');
      return;
    }
    
    try {
      await cartAPI.remove(itemId);
      fetchCart();
    } catch (error) {
      if (error.response?.status === 401) {
        navigate('/login');
      } else {
        alert(error.response?.data?.message || 'Ошибка удаления');
      }
    }
  };

  if (!isAuthenticated()) {
    return null; // Редирект уже произошёл в useEffect
  }

  if (loading) {
    return <div className="loading">Загрузка...</div>;
  }

  if (!cart || !cart.items || cart.items.length === 0) {
    return (
      <div className="container">
        <h1>Корзина</h1>
        <div className="empty-cart">
          <p>Корзина пуста</p>
          <Link to="/games" className="btn btn-primary">
            Перейти к каталогу
          </Link>
        </div>
      </div>
    );
  }

  return (
    <div className="cart-page">
      <div className="container">
        <h1>Корзина</h1>
        <div className="cart-content">
          <div className="cart-items">
            {cart.items.map((item) => (
              <div key={item.id} className="cart-item">
                <Link to={`/games/${item.game.id}`} className="cart-item-image">
                  <img src={item.game.imageUrl || '/placeholder-game.jpg'} alt={item.game.name} />
                </Link>
                <div className="cart-item-info">
                  <Link to={`/games/${item.game.id}`}>
                    <h3>{item.game.name}</h3>
                  </Link>
                  <p className="cart-item-price">
                    {item.game?.price?.toLocaleString('ru-RU') || '0'} ₽ за шт.
                  </p>
                </div>
                <div className="cart-item-actions">
                  <div className="quantity-control">
                    <button
                      onClick={() => handleUpdateQuantity(item.id, item.quantity - 1)}
                      disabled={item.quantity <= 1}
                    >
                      -
                    </button>
                    <span>{item.quantity}</span>
                    <button
                      onClick={() => handleUpdateQuantity(item.id, item.quantity + 1)}
                      disabled={item.quantity >= (item.game?.stock || 0)}
                    >
                      +
                    </button>
                  </div>
                  <p className="cart-item-total">
                    {(item.totalPrice || (item.game?.price * item.quantity) || 0).toLocaleString('ru-RU')} ₽
                  </p>
                  <button
                    onClick={() => handleRemove(item.id)}
                    className="btn-remove"
                  >
                    Удалить
                  </button>
                </div>
              </div>
            ))}
          </div>

          <div className="cart-summary">
            <h2>Итого</h2>
            <div className="summary-row">
              <span>Товаров:</span>
              <span>{cart.totalItems}</span>
            </div>
            <div className="summary-row total">
              <span>К оплате:</span>
              <span>{cart.totalAmount.toLocaleString('ru-RU')} ₽</span>
            </div>
            <Link to="/orders/new" className="btn btn-primary btn-block">
              Оформить заказ
            </Link>
          </div>
        </div>
      </div>
    </div>
  );
};

export default Cart;

