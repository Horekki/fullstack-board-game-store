import './Footer.css';

const Footer = () => {
  return (
    <footer className="footer">
      <div className="container">
        <div className="footer-content">
          <div className="footer-section">
            <h3>О нас</h3>
            <p>Магазин настольных игр для всей семьи</p>
          </div>

          <div className="footer-section">
            <h3>Контакты</h3>
            <p>Лучше позвонить, чем у кого-то занимать!</p>
            <p>Телефон: +8 (800) 555-35-35</p>
          </div>

          <div className="footer-section">
            <h3>Информация</h3>
            <p>Доставка и оплата</p>
            <p>Возврат товара</p>
            <p>Политика конфиденциальности</p>
          </div>
        </div>

        <div className="footer-bottom">
          <p>&copy; 2025 Настольные игры. Все права защищены.</p>
        </div>
      </div>
    </footer>
  );
};

export default Footer;

