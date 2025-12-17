import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import './Auth.css';

const Register = () => {
  const [formData, setFormData] = useState({
    email: '',
    username: '',
    password: '',
    confirmPassword: '',
  });
  const [errors, setErrors] = useState({});
  const [generalError, setGeneralError] = useState('');
  const [loading, setLoading] = useState(false);
  const { register } = useAuth();
  const navigate = useNavigate();

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData({
      ...formData,
      [name]: value,
    });
    // Очищаем ошибку для этого поля при вводе
    if (errors[name]) {
      setErrors({
        ...errors,
        [name]: '',
      });
    }
    if (generalError) {
      setGeneralError('');
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setErrors({});
    setGeneralError('');

    // Клиентская валидация совпадения паролей
    if (formData.password !== formData.confirmPassword) {
      setErrors({
        confirmPassword: 'Пароли не совпадают'
      });
      return;
    }

    setLoading(true);

    // Бэкенд ожидает confirmPassword
    const data = {
      email: formData.email,
      username: formData.username,
      password: formData.password,
      confirmPassword: formData.confirmPassword,
    };
    
    try {
      const result = await register(data);
      setLoading(false);
      if (result && result.success) {
        navigate('/');
      }
    } catch (error) {
      setLoading(false);
      // Обработка ошибок валидации от сервера
      if (error.response?.status === 400 && error.response?.data) {
        const serverErrors = error.response.data;
        
        // Если это объект с ошибками по полям (валидация от @Valid)
        if (typeof serverErrors === 'object' && !serverErrors.message && Object.keys(serverErrors).length > 0) {
          setErrors(serverErrors);
        } else if (serverErrors.message) {
          // Если это общее сообщение об ошибке (например, от BadRequestException)
          setGeneralError(serverErrors.message);
        } else {
          setGeneralError('Произошла ошибка при регистрации');
        }
      } else if (error.response?.status === 409) {
        // Конфликт (например, пользователь уже существует)
        setGeneralError(error.response?.data?.message || 'Пользователь с такими данными уже существует');
      } else {
        setGeneralError('Произошла ошибка при регистрации. Попробуйте еще раз.');
      }
    }
  };

  return (
    <div className="auth-page">
      <div className="auth-container">
        <h1>Регистрация</h1>
        <form onSubmit={handleSubmit} className="auth-form">
          {generalError && <div className="error-message">{generalError}</div>}

          <div className="form-group">
            <label>Email</label>
            <input
              type="email"
              name="email"
              value={formData.email}
              onChange={handleChange}
              required
              className={errors.email ? 'error' : ''}
            />
            {errors.email && <div className="field-error">{errors.email}</div>}
          </div>

          <div className="form-group">
            <label>Имя пользователя</label>
            <input
              type="text"
              name="username"
              value={formData.username}
              onChange={handleChange}
              required
              maxLength={30}
              className={errors.username ? 'error' : ''}
            />
            {errors.username && <div className="field-error">{errors.username}</div>}
          </div>

          <div className="form-group">
            <label>Пароль</label>
            <input
              type="password"
              name="password"
              value={formData.password}
              onChange={handleChange}
              required
              minLength={8}
              className={errors.password ? 'error' : ''}
            />
            <small>Минимум 8 символов, включая заглавные и строчные буквы</small>
            {errors.password && <div className="field-error">{errors.password}</div>}
          </div>

          <div className="form-group">
            <label>Повторите пароль</label>
            <input
              type="password"
              name="confirmPassword"
              value={formData.confirmPassword}
              onChange={handleChange}
              required
              className={errors.confirmPassword ? 'error' : ''}
            />
            {errors.confirmPassword && <div className="field-error">{errors.confirmPassword}</div>}
          </div>

          <button type="submit" className="btn btn-primary btn-block" disabled={loading}>
            {loading ? 'Регистрация...' : 'Зарегистрироваться'}
          </button>
        </form>

        <p className="auth-link">
          Уже есть аккаунт? <Link to="/login">Войти</Link>
        </p>
      </div>
    </div>
  );
};

export default Register;

