import { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { loadStripe } from '@stripe/stripe-js';
import { Elements, CardElement, useStripe, useElements } from '@stripe/react-stripe-js';
import { paymentsAPI, ordersAPI } from '../services/api';
import { useAuth } from '../context/AuthContext';
import './Payment.css';

// Компонент формы оплаты
const PaymentForm = ({ order, onSuccess, onError }) => {
  const stripe = useStripe();
  const elements = useElements();
  const [processing, setProcessing] = useState(false);
  const [error, setError] = useState('');

  const handleSubmit = async (event) => {
    event.preventDefault();

    if (!stripe || !elements) {
      return;
    }

    setProcessing(true);
    setError('');

    try {
      const cardElement = elements.getElement(CardElement);

      // Создаем платеж на бэкенде
      const paymentResponse = await paymentsAPI.createPayment(order.id);
      const { clientSecret, paymentIntentId } = paymentResponse.data;

      // Подтверждаем платеж через Stripe
      const result = await stripe.confirmCardPayment(clientSecret, {
        payment_method: {
          card: cardElement,
          billing_details: {
            email: order.user?.email || '',
          },
        }
      });

      if (result.error) {
        setError(result.error.message);
        setProcessing(false);
        onError(result.error);
      } else {
        // Платеж успешен - webhook автоматически обновит статус
        // Но мы можем сразу подтвердить на фронтенде для быстрого обновления
        try {
          await paymentsAPI.confirmPayment({
            orderId: order.id,
            paymentIntentId: paymentIntentId
          });
          onSuccess();
        } catch (confirmError) {
          // Webhook обновит статус автоматически, просто переходим к заказам
          console.log('Webhook обновит статус автоматически');
          onSuccess();
        }
      }
    } catch (err) {
      console.error('Ошибка платежа:', err);
      const errorMessage = err.response?.data?.message || 'Произошла ошибка при обработке платежа';
      setError(errorMessage);
      setProcessing(false);
      onError(err);
    }
  };

  const cardElementOptions = {
    style: {
      base: {
        fontSize: '16px',
        color: '#424770',
        '::placeholder': {
          color: '#aab7c4',
        },
      },
      invalid: {
        color: '#9e2146',
      },
    },
  };

  return (
    <form onSubmit={handleSubmit} className="payment-form">
      <div className="card-element-wrapper">
        <label>Данные карты</label>
        <div className="card-element-container">
          <CardElement options={cardElementOptions} />
        </div>
      </div>

      {error && (
        <div className="error-message">
          {error}
        </div>
      )}

      <button
        type="submit"
        className="btn btn-primary btn-large btn-block"
        disabled={!stripe || processing}
      >
        {processing ? 'Обработка платежа...' : `Оплатить ${order.totalAmount?.toLocaleString('ru-RU')} ₽`}
      </button>

      <div className="test-card-info">
        <p><strong>Тестовые карты Stripe:</strong></p>
        <ul>
          <li>Успешная оплата: <strong>4242 4242 4242 4242</strong></li>
          <li>Ошибка: <strong>4000 0000 0000 0002</strong></li>
          <li>Требуется 3D Secure: <strong>4000 0027 6000 3184</strong></li>
        </ul>
        <p className="note">Используйте любую будущую дату и CVC (например, 12/25 и 123)</p>
      </div>
    </form>
  );
};

const Payment = () => {
  const { orderId } = useParams();
  const navigate = useNavigate();
  const { isAuthenticated } = useAuth();
  const [order, setOrder] = useState(null);
  const [loading, setLoading] = useState(true);
  const [stripePromise, setStripePromise] = useState(null);

  useEffect(() => {
    if (!isAuthenticated()) {
      navigate('/login');
      return;
    }
    initializeStripe();
    fetchOrder();
  }, [orderId, isAuthenticated, navigate]);

  const initializeStripe = async () => {
    try {
      const stripePublishableKey = import.meta.env.VITE_STRIPE_PUBLIC_KEY || 
        'pk_test_51SEstYIEVuekpyyqGLiohY7dsspXifZzSfa4Wu51VPFt8FAbxxzoZ0KV9unlj3ZRwPImb6hbuDIRcoJwwiqfdLcJ008iqF2wSY';
      
      const stripe = await loadStripe(stripePublishableKey);
      setStripePromise(stripe);
    } catch (error) {
      console.error('Ошибка загрузки Stripe:', error);
    }
  };

  const fetchOrder = async () => {
    try {
      const response = await ordersAPI.getById(orderId);
      setOrder(response.data);
      
      // Проверяем, что заказ не оплачен
      if (response.data.paymentStatus === 'Онлайн') {
        alert('Заказ уже оплачен');
        navigate('/orders');
      }
    } catch (error) {
      console.error('Ошибка загрузки заказа:', error);
      alert('Ошибка загрузки заказа');
      navigate('/orders');
    } finally {
      setLoading(false);
    }
  };

  const handlePaymentSuccess = () => {
    alert('Платеж успешно обработан!');
    navigate('/orders');
  };

  const handlePaymentError = (error) => {
    console.error('Ошибка платежа:', error);
  };

  if (loading) {
    return <div className="loading">Загрузка...</div>;
  }

  if (!order) {
    return (
      <div className="container">
        <div className="error">Заказ не найден</div>
      </div>
    );
  }

  return (
    <div className="payment-page">
      <div className="container">
        <h1>Оплата заказа #{order.id}</h1>
        
        <div className="payment-content">
          <div className="order-summary-payment">
            <h2>Детали заказа</h2>
            <div className="summary-item">
              <span>Сумма к оплате:</span>
              <strong>{order.totalAmount?.toLocaleString('ru-RU')} ₽</strong>
            </div>
            {order.orderItems && order.orderItems.length > 0 && (
              <div className="payment-items">
                <h3>Товары:</h3>
                {order.orderItems.map((item) => (
                  <div key={item.id} className="payment-item">
                    <span>{item.game?.name || 'Игра'}</span>
                    <span>{item.quantity} шт. × {item.priceAtPurchase?.toLocaleString('ru-RU')} ₽</span>
                  </div>
                ))}
              </div>
            )}
            {order.pickupPoint && (
              <div className="pickup-info-payment">
                <h3>Пункт выдачи:</h3>
                <p><strong>{order.pickupPoint.name}</strong></p>
                <p>{order.pickupPoint.address}</p>
                <p>Часы работы: {order.pickupPoint.workingHours}</p>
              </div>
            )}
            {order.pickupCode && (
              <div className="pickup-code-payment" style={{
                marginTop: '1rem',
                padding: '1rem',
                backgroundColor: '#e7f3ff',
                borderRadius: '8px',
                border: '2px solid #007bff',
                textAlign: 'center'
              }}>
                <strong style={{ fontSize: '0.9rem', color: '#666', display: 'block', marginBottom: '0.5rem' }}>
                  Код для получения заказа:
                </strong>
                <div style={{
                  fontSize: '1.8rem',
                  fontWeight: 'bold',
                  color: '#007bff',
                  letterSpacing: '0.3em',
                  fontFamily: 'monospace',
                  padding: '0.5rem',
                  backgroundColor: 'white',
                  borderRadius: '4px'
                }}>{order.pickupCode}</div>
              </div>
            )}
          </div>

          <div className="payment-form-section">
            <h2>Оплата картой</h2>
            
            {!stripePromise ? (
              <div className="stripe-loading">
                <p>Загрузка Stripe...</p>
                <p className="help-text">
                  Если Stripe не загружается, убедитесь что установлены пакеты:<br />
                  <code>npm install @stripe/stripe-js @stripe/react-stripe-js</code>
                </p>
              </div>
            ) : (
              <Elements stripe={stripePromise}>
                <PaymentForm 
                  order={order}
                  onSuccess={handlePaymentSuccess}
                  onError={handlePaymentError}
                />
              </Elements>
            )}

            <button
              type="button"
              onClick={() => navigate('/orders')}
              className="btn btn-secondary btn-block"
              style={{ marginTop: '1rem' }}
            >
              Отменить
            </button>
          </div>
        </div>
      </div>
    </div>
  );
};

export default Payment;
