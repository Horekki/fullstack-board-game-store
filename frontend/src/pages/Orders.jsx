import { useState, useEffect } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { ordersAPI } from '../services/api';
import { useAuth } from '../context/AuthContext';
import './Orders.css';

const Orders = () => {
  const navigate = useNavigate();
  const { isAuthenticated } = useAuth();
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    // Проверяем авторизацию перед загрузкой
    if (!isAuthenticated()) {
      navigate('/login', { replace: true });
      return;
    }
    fetchOrders();
  }, [isAuthenticated, navigate]);

  const fetchOrders = async () => {
    if (!isAuthenticated()) {
      navigate('/login');
      return;
    }
    
    try {
      const response = await ordersAPI.getMyOrders();
      // API возвращает Page объект с полем content
      const ordersData = response.data?.content || response.data || [];
      setOrders(Array.isArray(ordersData) ? ordersData : []);
      
      // Отладочный вывод для проверки кодов
      console.log('Загружены заказы:', ordersData.map(o => ({ id: o.id, pickupCode: o.pickupCode })));
    } catch (error) {
      console.error('Ошибка загрузки заказов:', error);
      if (error.response?.status === 401) {
        navigate('/login');
      }
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return <div className="loading">Загрузка...</div>;
  }

  if (orders.length === 0) {
    return (
      <div className="container">
        <h1>Мои заказы</h1>
        <div className="empty-orders">
          <p>У вас пока нет заказов</p>
          <Link to="/games" className="btn btn-primary">
            Перейти к каталогу
          </Link>
        </div>
      </div>
    );
  }

  return (
    <div className="orders-page">
      <div className="container">
        <h1>Мои заказы</h1>
        <div className="orders-list">
          {orders.map((order) => (
            <div key={order.id} className="order-card">
              <div className="order-header">
                <div>
                  <h3>Заказ №{order.id}</h3>
                  <p className="order-date">
                    {new Date(order.createdAt).toLocaleDateString('ru-RU', {
                      year: 'numeric',
                      month: 'long',
                      day: 'numeric',
                    })}
                  </p>
                  {order.pickupCode && (
                    <div style={{ 
                      marginTop: '0.5rem',
                      padding: '0.5rem 1rem',
                      backgroundColor: '#e7f3ff',
                      borderRadius: '6px',
                      display: 'inline-block'
                    }}>
                      <span style={{ fontSize: '0.85rem', color: '#666', marginRight: '0.5rem' }}>Код получения:</span>
                      <span style={{ 
                        fontSize: '1.3rem', 
                        fontWeight: 'bold', 
                        color: '#007bff',
                        letterSpacing: '0.2em',
                        fontFamily: 'monospace'
                      }}>{order.pickupCode}</span>
                    </div>
                  )}
                </div>
                <div className="order-status">
                  <span className={`status-badge ${(order.status || '').toLowerCase().replace(/\s/g, '-')}`}>
                    {order.status || 'Не указан'}
                  </span>
                </div>
              </div>
              
              <div className="order-items">
                {order.orderItems && order.orderItems.length > 0 ? (
                  order.orderItems.map((item) => (
                    <div key={item.id} className="order-item">
                      <img src={item.game?.imageUrl || '/placeholder-game.jpg'} alt={item.game?.name} />
                      <div className="order-item-info">
                        <h4>{item.game?.name || 'Игра удалена'}</h4>
                        <p>Количество: {item.quantity} шт.</p>
                        <p>Цена за шт.: {item.priceAtPurchase?.toLocaleString('ru-RU') || '0'} ₽</p>
                        <p>Сумма: {(item.totalPrice || (item.priceAtPurchase * item.quantity) || 0).toLocaleString('ru-RU')} ₽</p>
                      </div>
                    </div>
                  ))
                ) : (
                  <p>Нет товаров в заказе</p>
                )}
              </div>

              <div className="order-footer">
                <div className="order-info-section">
                  {order.pickupPoint && (
                    <div className="pickup-info">
                      <strong>Пункт выдачи:</strong>
                      <p>{order.pickupPoint.name}</p>
                      <p className="pickup-address">{order.pickupPoint.address}</p>
                      <p className="pickup-hours">Часы работы: {order.pickupPoint.workingHours}</p>
                    </div>
                  )}
                  {order.pickupCode && (
                    <div className="pickup-code-section" style={{ 
                      marginTop: order.pickupPoint ? '1rem' : '0',
                      padding: '1rem',
                      backgroundColor: '#f8f9fa',
                      borderRadius: '8px',
                      border: '2px solid #007bff'
                    }}>
                      <strong style={{ fontSize: '0.9rem', color: '#666' }}>Код для получения заказа:</strong>
                      <div style={{ 
                        marginTop: '0.5rem',
                        fontSize: '1.5rem', 
                        fontWeight: 'bold', 
                        color: '#007bff',
                        letterSpacing: '0.3em',
                        fontFamily: 'monospace',
                        textAlign: 'center',
                        padding: '0.5rem',
                        backgroundColor: 'white',
                        borderRadius: '4px'
                      }}>{order.pickupCode}</div>
                    </div>
                  )}
                </div>
                <div className="order-summary-section">
                  <div className="order-total">
                    <strong>Итого: {order.totalAmount?.toLocaleString('ru-RU') || '0'} ₽</strong>
                  </div>
                  <div className="order-payment">
                    <span className={`payment-badge ${order.paymentStatus === 'Онлайн' ? 'paid' : 'pending'}`}>
                      Оплата: {order.paymentStatus || 'Не указано'}
                    </span>
                  </div>
                </div>
              </div>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
};

export default Orders;

