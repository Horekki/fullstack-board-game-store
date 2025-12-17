import { createContext, useState, useContext, useEffect } from 'react';
import { authAPI } from '../services/api';

const AuthContext = createContext(null);

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    // Проверяем, есть ли сохранённый пользователь
    const savedUser = localStorage.getItem('user');
    const token = localStorage.getItem('token');
    
    // Удаляем старый authToken, если он есть
    if (localStorage.getItem('authToken')) {
      localStorage.removeItem('authToken');
    }
    
    if (savedUser && token) {
      try {
        setUser(JSON.parse(savedUser));
      } catch (error) {
        console.error('Ошибка при загрузке пользователя:', error);
        localStorage.removeItem('user');
        localStorage.removeItem('token');
        localStorage.removeItem('authToken');
      }
    }
    setLoading(false);
  }, []);

  const login = async (emailOrUsername, password) => {
    try {
      const response = await authAPI.login({ emailOrUsername, password });
      const { token, userId, username, email, role } = response.data;
      
      // Создаём объект пользователя из полей ответа
      const userData = {
        id: userId,
        username,
        email,
        role
      };
      
      // Удаляем старые токены (если есть)
      localStorage.removeItem('authToken');
      
      localStorage.setItem('token', token);
      localStorage.setItem('user', JSON.stringify(userData));
      setUser(userData);
      
      return { success: true };
    } catch (error) {
      return {
        success: false,
        error: error.response?.data?.message || 'Ошибка входа',
      };
    }
  };

  const register = async (data) => {
    const response = await authAPI.register(data);
    const { token, userId, username, email, role } = response.data;
    
    // Создаём объект пользователя из полей ответа
    const userData = {
      id: userId,
      username,
      email,
      role
    };
    
    // Удаляем старые токены (если есть)
    localStorage.removeItem('authToken');
    
    localStorage.setItem('token', token);
    localStorage.setItem('user', JSON.stringify(userData));
    setUser(userData);
    
    return { success: true };
  };

  const logout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('authToken'); // Удаляем старый токен, если есть
    localStorage.removeItem('user');
    setUser(null);
  };

  const isAdmin = () => {
    return user?.role === 'Администратор';
  };

  const isAuthenticated = () => {
    return !!user;
  };

  return (
    <AuthContext.Provider
      value={{
        user,
        loading,
        login,
        register,
        logout,
        isAdmin,
        isAuthenticated,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
};

export const useAuth = () => {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth должен использоваться внутри AuthProvider');
  }
  return context;
};

