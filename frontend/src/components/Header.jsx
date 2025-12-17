import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import './Header.css';

const Header = () => {
  const { user, logout, isAdmin } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/');
  };

  return (
    <header className="header">
      <div className="container">
        <div className="header-content">
          <Link to="/" className="logo">
            🎲 Настольные игры
          </Link>
          
          <nav className="nav">
            <Link to="/games" className="nav-link">
              Каталог
            </Link>
            
            {user && !isAdmin() && (
              <>
                <Link to="/cart" className="nav-link">
                  Корзина
                </Link>
                <Link to="/favorites" className="nav-link">
                  Избранное
                </Link>
                <Link to="/orders" className="nav-link">
                  Заказы
                </Link>
              </>
            )}
            
            {isAdmin() && (
              <Link to="/admin" className="nav-link">
                Админ-панель
              </Link>
            )}
          </nav>

          <div className="header-actions">
            {user ? (
              <div className="user-menu">
                <Link to="/profile" className="user-name">
                  {user.username}
                </Link>
                <button onClick={handleLogout} className="btn-logout">
                  Выйти
                </button>
              </div>
            ) : (
              <div className="auth-buttons">
                <Link to="/login" className="btn btn-secondary">
                  Вход
                </Link>
                <Link to="/register" className="btn btn-primary">
                  Регистрация
                </Link>
              </div>
            )}
          </div>
        </div>
      </div>
    </header>
  );
};

export default Header;

