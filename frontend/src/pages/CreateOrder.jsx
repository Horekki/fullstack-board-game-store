import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { cartAPI, ordersAPI, pickupPointsAPI, paymentsAPI } from '../services/api';
import { useAuth } from '../context/AuthContext';
import './CreateOrder.css';

const CreateOrder = () => {
  const navigate = useNavigate();
  const { isAuthenticated } = useAuth();
  const [cart, setCart] = useState(null);
  const [pickupPoints, setPickupPoints] = useState([]);
  const [selectedPickupPoint, setSelectedPickupPoint] = useState('');
  const [paymentMethod, setPaymentMethod] = useState('При получении');
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    if (!isAuthenticated()) {
      navigate('/login');
      return;
    }
    fetchData();
  }, [isAuthenticated, navigate]);

  const fetchData = async () => {
    try {
      const [cartRes, pointsRes] = await Promise.all([
        cartAPI.get(),
        pickupPointsAPI.getAll(),
      ]);
      
      const items = cartRes.data || [];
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
      setPickupPoints(pointsRes.data || []);
      
      if (pointsRes.data && pointsRes.data.length > 0) {
        setSelectedPickupPoint(pointsRes.data[0].id.toString());
      }
    } catch (error) {
      console.error('Ошибка загрузки данных:', error);
      alert('Ошибка загрузки данных');
    } finally {
      setLoading(false);
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    
    if (!selectedPickupPoint) {
      alert('Выберите пункт выдачи');
      return;
    }

    if (!cart || cart.items.length === 0) {
      alert('Корзина пуста');
      return;
    }

    setSubmitting(true);
    try {
      const orderData = {
        pickupPointId: parseInt(selectedPickupPoint),
        paymentMethod: paymentMethod
      };
      
      const orderResponse = await ordersAPI.create(orderData);
      const orderId = orderResponse.data.id;
      
      // Если оплата онлайн - перенаправляем на страницу оплаты Stripe
      if (paymentMethod === 'Онлайн') {
        // Перенаправляем на страницу оплаты с ID заказа
        navigate(`/payment/${orderId}`);
      } else {
        // Оплата при получении - просто переходим к заказам
        alert('Заказ успешно оформлен!');
        navigate('/orders');
      }
    } catch (error) {
      alert(error.response?.data?.message || 'Ошибка оформления заказа');
    } finally {
      setSubmitting(false);
    }
  };

  if (loading) {
    return <div className="loading">Загрузка...</div>;
  }

  if (!cart || cart.items.length === 0) {
    return (
      <div className="container">
        <h1>Оформление заказа</h1>
        <div className="empty-cart">
          <p>Корзина пуста</p>
          <button onClick={() => navigate('/games')} className="btn btn-primary">
            Перейти к каталогу
          </button>
        </div>
      </div>
    );
  }

  return (
    <div className="create-order-page">
      <div className="container">
        <h1>Оформление заказа</h1>
        
        <form onSubmit={handleSubmit} className="order-form">
          <div className="order-form-content">
            <div className="order-details">
              <h2>Детали заказа</h2>
              
              <div className="form-section">
                <h3>Товары в заказе</h3>
                <div className="order-items-list">
                  {cart.items.map((item) => (
                    <div key={item.id} className="order-item-summary">
                      <img 
                        src={item.game?.imageUrl || '/placeholder-game.jpg'} 
                        alt={item.game?.name}
                        className="order-item-image"
                      />
                      <div className="order-item-info">
                        <h4>{item.game?.name}</h4>
                        <p>Количество: {item.quantity} шт.</p>
                        <p>Цена: {item.game?.price?.toLocaleString('ru-RU')} ₽ за шт.</p>
                      </div>
                      <div className="order-item-total">
                        {(item.totalPrice || (item.game?.price * item.quantity) || 0).toLocaleString('ru-RU')} ₽
                      </div>
                    </div>
                  ))}
                </div>
              </div>

              <div className="form-section">
                <h3>Пункт выдачи</h3>
                <div className="form-group">
                  <label>Выберите пункт выдачи *</label>
                  <select
                    value={selectedPickupPoint}
                    onChange={(e) => setSelectedPickupPoint(e.target.value)}
                    required
                    className="form-select"
                  >
                    <option value="">Выберите пункт выдачи</option>
                    {pickupPoints.map((point) => (
                      <option key={point.id} value={point.id}>
                        {point.name} - {point.address} ({point.workingHours})
                      </option>
                    ))}
                  </select>
                </div>
              </div>

              <div className="form-section">
                <h3>Способ оплаты</h3>
                <div className="form-group">
                  <label>
                    <input
                      type="radio"
                      value="При получении"
                      checked={paymentMethod === 'При получении'}
                      onChange={(e) => setPaymentMethod(e.target.value)}
                    />
                    При получении (наличными или картой)
                  </label>
                </div>
                <div className="form-group">
                  <label>
                    <input
                      type="radio"
                      value="Онлайн"
                      checked={paymentMethod === 'Онлайн'}
                      onChange={(e) => setPaymentMethod(e.target.value)}
                    />
                    Онлайн (через Stripe)
                  </label>
                </div>
              </div>
            </div>

            <div className="order-summary">
              <h2>Итого</h2>
              <div className="summary-row">
                <span>Товаров:</span>
                <span>{cart.totalItems} шт.</span>
              </div>
              <div className="summary-row total">
                <span>К оплате:</span>
                <span>{cart.totalAmount.toLocaleString('ru-RU')} ₽</span>
              </div>
              <button
                type="submit"
                className="btn btn-primary btn-large btn-block"
                disabled={submitting}
              >
                {submitting ? 'Оформление...' : 'Оформить заказ'}
              </button>
              <button
                type="button"
                onClick={() => navigate('/cart')}
                className="btn btn-secondary btn-block"
              >
                Вернуться в корзину
              </button>
            </div>
          </div>
        </form>
      </div>
    </div>
  );
};

export default CreateOrder;
