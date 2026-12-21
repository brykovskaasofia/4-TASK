import { createRoot } from 'react-dom/client';
import './styles.css';

function ListIcon() {
  return <span className="list-icon" aria-hidden="true"><i /><i /><i /></span>;
}

function App() {
  return (
    <>
      <header className="app-header">
        <div className="frame brand"><ListIcon /> Phone Book</div>
      </header>

      <main className="frame workspace">
        <h1>Телефонный справочник</h1>
      </main>
    </>
  );
}

createRoot(document.getElementById('root')).render(<App />);