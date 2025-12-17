import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { userAPI } from '../services/api';
import { useAuth } from '../context/AuthContext';
import './Profile.css';

const Profile = () => {
  const navigate = useNavigate();
  const { user: authUser, isAuthenticated } = useAuth();
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);
  const [editing, setEditing] = useState(false);
  const [formData, setFormData] = useState({
    username: '',
    password: '',
    newPassword: '',
  });

  useEffect(() => {
    // Проверяем авторизацию перед загрузкой
    if (!isAuthenticated()) {
      navigate('/login', { replace: true });
      return;
    }
    fetchUser();
  }, [isAuthenticated, navigate]);

  const fetchUser = async () => {
    if (!isAuthenticated()) {
      navigate('/login');
      return;
    }
    
    try {
      const response = await userAPI.getCurrent();
      console.log('Данные пользователя:', response.data);
      const userData = response.data;
      setUser(userData);
      setFormData({
        username: userData.username || authUser?.username || '',
        password: '',
        newPassword: '',
      });
    } catch (error) {
      console.error('Ошибка загрузки профиля:', error);
      console.error('Детали ошибки:', error.response?.data);
      // Если не удалось загрузить, показываем данные из контекста
      if (authUser) {
        setUser({
          email: authUser.email,
          username: authUser.username,
          role: authUser.role
        });
        setFormData({
          username: authUser.username || '',
          password: '',
          newPassword: '',
        });
      }
      alert('Не удалось загрузить данные профиля. Попробуйте обновить страницу.');
    } finally {
      setLoading(false);
    }
  };

  const handleChange = (e) => {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value,
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      const updateData = {
        username: formData.username,
      };
      
      // Если указан новый пароль, меняем пароль
      // В бэкенде password - это новый пароль, confirmPassword - подтверждение
      if (formData.newPassword) {
        if (formData.newPassword.length < 8) {
          alert('Новый пароль должен быть не менее 8 символов');
          return;
        }
        if (!formData.password) {
          alert('Введите текущий пароль для смены пароля');
          return;
        }
        // Новый пароль передаем в password, а подтверждение в confirmPassword
        updateData.password = formData.newPassword;
        updateData.confirmPassword = formData.newPassword;
      }
      
      await userAPI.update(updateData);
      await fetchUser();
      setEditing(false);
      setFormData({
        ...formData,
        password: '',
        newPassword: ''
      });
      alert('Профиль успешно обновлён!');
    } catch (error) {
      console.error('Ошибка обновления:', error);
      alert(error.response?.data?.message || 'Ошибка обновления профиля');
    }
  };

  if (loading) {
    return <div className="loading">Загрузка...</div>;
  }

  if (!user) {
    return (
      <div className="profile-page">
        <div className="container">
          <h1>Мой профиль</h1>
          <div className="error-message">
            <p>Не удалось загрузить данные профиля</p>
            <button onClick={fetchUser} className="btn btn-primary">
              Попробовать снова
            </button>
          </div>
        </div>
      </div>
    );
  }

  // Форматируем роль для отображения
  const formatRole = (role) => {
    if (!role) return 'Пользователь';
    // Роль может приходить как enum name: "Пользователь" или "Администратор"
    const roleStr = String(role);
    if (roleStr === 'Пользователь' || roleStr === 'Администратор') {
      return roleStr;
    }
    // Если в другом формате, пытаемся преобразовать
    return roleStr.replace(/_/g, ' ');
  };

  return (
    <div className="profile-page">
      <div className="container">
        <h1>Мой профиль</h1>
        <div className="profile-content">
          <div className="profile-info">
            <h2>Личная информация</h2>
            {!editing ? (
              <div className="profile-details">
                <div className="detail-item">
                  <span className="detail-label">Email:</span>
                  <span className="detail-value">{user?.email || 'Не указан'}</span>
                </div>
                <div className="detail-item">
                  <span className="detail-label">Имя пользователя:</span>
                  <span className="detail-value">{user?.username || 'Не указано'}</span>
                </div>
                <div className="detail-item">
                  <span className="detail-label">Роль:</span>
                  <span className={`detail-value role-badge ${user?.role === 'Администратор' ? 'role-admin' : 'role-user'}`}>
                    {formatRole(user?.role)}
                  </span>
                </div>
                {user?.createdAt && (
                  <div className="detail-item">
                    <span className="detail-label">Дата регистрации:</span>
                    <span className="detail-value">
                      {new Date(user.createdAt).toLocaleDateString('ru-RU', {
                        year: 'numeric',
                        month: 'long',
                        day: 'numeric'
                      })}
                    </span>
                  </div>
                )}
                {user?.isBlocked !== undefined && (
                  <div className="detail-item">
                    <span className="detail-label">Статус аккаунта:</span>
                    <span className={`detail-value ${user.isBlocked ? 'status-blocked' : 'status-active'}`}>
                      {user.isBlocked ? 'Заблокирован' : 'Активен'}
                    </span>
                  </div>
                )}
                <div className="profile-actions">
                  <button onClick={() => setEditing(true)} className="btn btn-primary">
                    Редактировать профиль
                  </button>
                </div>
              </div>
            ) : (
              <form onSubmit={handleSubmit} className="profile-form">
                <div className="form-group">
                  <label>Имя пользователя</label>
                  <input
                    type="text"
                    name="username"
                    value={formData.username}
                    onChange={handleChange}
                    maxLength={30}
                    required
                  />
                </div>
                <div className="form-group">
                  <label>Текущий пароль (для смены пароля)</label>
                  <input
                    type="password"
                    name="password"
                    value={formData.password}
                    onChange={handleChange}
                  />
                </div>
                <div className="form-group">
                  <label>Новый пароль</label>
                  <input
                    type="password"
                    name="newPassword"
                    value={formData.newPassword}
                    onChange={handleChange}
                  />
                </div>
                <div className="form-actions">
                  <button type="submit" className="btn btn-primary">
                    Сохранить
                  </button>
                  <button
                    type="button"
                    onClick={() => {
                      setEditing(false);
                      fetchUser();
                    }}
                    className="btn btn-secondary"
                  >
                    Отмена
                  </button>
                </div>
              </form>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};

export default Profile;

