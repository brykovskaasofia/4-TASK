import { useEffect, useState } from 'react';
import { createRoot } from 'react-dom/client';
import { listSubscribers, searchSubscribers } from './api.js';
import './styles.css';

const NO_FILTER = { field: 'surname', value: '' };

function ListIcon() {
  return <span className="list-icon" aria-hidden="true"><i /><i /><i /></span>;
}

function App() {
  const [subscribers, setSubscribers] = useState([]);
  const [searchField, setSearchField] = useState('surname');
  const [searchText, setSearchText] = useState('');
  const [filter, setFilter] = useState(NO_FILTER);
  const [attempt, setAttempt] = useState(0);
  const [loading, setLoading] = useState(true);
  const [loadError, setLoadError] = useState(false);

  useEffect(() => {
    const controller = new AbortController();
    const request = filter.value
      ? searchSubscribers(filter.field, filter.value, controller.signal)
      : listSubscribers(controller.signal);

    request
      .then((data) => {
        setSubscribers(data);
        setLoadError(false);
      })
      .catch(() => {
        if (!controller.signal.aborted) {
          setLoadError(true);
        }
      })
      .finally(() => {
        if (!controller.signal.aborted) {
          setLoading(false);
        }
      });

    return () => controller.abort();
  }, [attempt, filter]);

  function retry() {
    setLoadError(false);
    setLoading(true);
    setAttempt((previous) => previous + 1);
  }

  function search(event) {
    event.preventDefault();
    setFilter({ field: searchField, value: searchText.trim() });
  }

  function resetSearch() {
    setSearchText('');
    setFilter(NO_FILTER);
  }

  return (
    <>
      <header className="app-header">
        <div className="frame brand"><ListIcon /> Phone Book</div>
      </header>

      <main className="frame workspace">
        <h1>Телефонный справочник</h1>

        <section className="contacts" aria-labelledby="contacts-heading">
          <div className="section-heading">
            <h2 id="contacts-heading">
              {filter.value ? 'Результаты поиска' : 'Все абоненты'}
            </h2>
            {!loading && !loadError && (
              <span className="count" aria-label={'Количество абонентов: ' + subscribers.length}>
                {subscribers.length}
              </span>
            )}
          </div>

          <form className="search-form" onSubmit={search}>
            <label className="sr-only" htmlFor="search-field">Искать по</label>
            <select
              id="search-field"
              value={searchField}
              onChange={(event) => setSearchField(event.target.value)}
            >
              <option value="surname">По фамилии</option>
              <option value="phone">По телефону</option>
            </select>
            <label className="sr-only" htmlFor="search-text">Строка поиска</label>
            <input
              id="search-text"
              placeholder={searchField === 'surname' ? 'Введите фамилию' : 'Введите номер телефона'}
              value={searchText}
              onChange={(event) => setSearchText(event.target.value)}
            />
            <button className="primary" type="submit" disabled={!searchText.trim()}>Найти</button>
            <button type="button" onClick={resetSearch} disabled={!searchText && !filter.value}>
              Сбросить
            </button>
          </form>

          {loading && <p className="notice" role="status">Загружаем справочник…</p>}
          {loadError && (
            <div className="notice">
              <p>Не удалось загрузить данные. Проверьте, запущен ли Spring Boot.</p>
              <button type="button" onClick={retry}>Повторить</button>
            </div>
          )}
          {!loading && !loadError && subscribers.length === 0 && (
            <div className="notice empty-state">
              <ListIcon />
              <p>{filter.value ? 'Никого не найдено' : 'Справочник пуст'}</p>
            </div>
          )}

          {subscribers.length > 0 && (
            <ul className="contact-list">
              {subscribers.map((subscriber) => (
                <li key={subscriber.id} className="contact">
                  <div className="contact-info">
                    <span className="contact-name">{subscriber.surname} {subscriber.name}</span>
                    <span className="contact-phones">
                      {[subscriber.phone1, subscriber.phone2, subscriber.phone3]
                        .filter(Boolean)
                        .join(', ')}
                    </span>
                  </div>
                </li>
              ))}
            </ul>
          )}
        </section>
      </main>
    </>
  );
}

createRoot(document.getElementById('root')).render(<App />);