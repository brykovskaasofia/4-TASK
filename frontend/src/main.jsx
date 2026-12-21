import { useEffect, useState } from 'react';
import { createRoot } from 'react-dom/client';
import {
  createSubscriber,
  deleteSubscriber,
  listSubscribers,
  searchSubscribers,
  updateSubscriber,
} from './api.js';
import './styles.css';

const FIELDS = [
  { key: 'surname', label: 'Фамилия', wide: true, required: true },
  { key: 'name', label: 'Имя', wide: true },
  { key: 'phone1', label: 'Телефон 1', required: true },
  { key: 'phone2', label: 'Телефон 2' },
  { key: 'phone3', label: 'Телефон 3' },
];

const EMPTY = { surname: '', name: '', phone1: '', phone2: '', phone3: '' };
const NO_FILTER = { field: 'surname', value: '' };

function toPayload(values) {
  const payload = {};
  for (const { key } of FIELDS) {
    payload[key] = values[key].trim();
  }
  return payload;
}

function isValid(payload) {
  return payload.surname !== '' && payload.phone1 !== '';
}

function ListIcon() {
  return <span className="list-icon" aria-hidden="true"><i /><i /><i /></span>;
}

function Fields({ values, onChange, disabled, prefix }) {
  return (
    <div className="fields">
      {FIELDS.map(({ key, label, wide, required }) => (
        <div className={wide ? 'field wide' : 'field'} key={key}>
          <label htmlFor={prefix + key}>{label}</label>
          <input
            id={prefix + key}
            value={values[key]}
            onChange={(event) => onChange({ ...values, [key]: event.target.value })}
            disabled={disabled}
            required={required}
          />
        </div>
      ))}
    </div>
  );
}

function App() {
  const [subscribers, setSubscribers] = useState([]);
  const [form, setForm] = useState(EMPTY);
  const [edit, setEdit] = useState(null);
  const [searchField, setSearchField] = useState('surname');
  const [searchText, setSearchText] = useState('');
  const [filter, setFilter] = useState(NO_FILTER);
  const [attempt, setAttempt] = useState(0);
  const [loading, setLoading] = useState(true);
  const [loadError, setLoadError] = useState(false);
  const [saving, setSaving] = useState(false);
  const [message, setMessage] = useState('');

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

  const unavailable = loading || loadError || saving;

  function reload() {
    setAttempt((previous) => previous + 1);
  }

  function retry() {
    setLoadError(false);
    setLoading(true);
    reload();
  }

  async function save(action, errorMessage) {
    setSaving(true);
    setMessage('');
    try {
      await action();
    } catch (error) {
      setMessage(error.serverMessage || errorMessage);
    } finally {
      setSaving(false);
    }
  }

  function add(event) {
    event.preventDefault();
    const payload = toPayload(form);
    if (unavailable || !isValid(payload)) return;

    save(async () => {
      await createSubscriber(payload);
      setForm(EMPTY);
      reload();
    }, 'Не удалось добавить абонента. Попробуйте ещё раз.');
  }

  function rename(event) {
    event.preventDefault();
    const payload = toPayload(edit);
    if (unavailable || !isValid(payload)) return;

    save(async () => {
      await updateSubscriber(edit.id, payload);
      setEdit(null);
      reload();
    }, 'Не удалось сохранить изменения. Попробуйте ещё раз.');
  }

  function remove(id) {
    if (unavailable) return;

    save(async () => {
      await deleteSubscriber(id);
      reload();
    }, 'Не удалось удалить абонента. Попробуйте ещё раз.');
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

        <form className="card add-form" onSubmit={add}>
          <h2>Новый абонент</h2>
          <Fields values={form} onChange={setForm} disabled={unavailable} prefix="new-" />
          <div className="actions">
            <button
              className="primary"
              type="submit"
              disabled={unavailable || !isValid(toPayload(form))}
            >
              <span aria-hidden="true">+</span> Добавить
            </button>
          </div>
        </form>

        {message && <p className="error" role="alert">{message}</p>}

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
              <p className="error" role="alert">Не удалось загрузить данные. Проверьте, запущен ли Spring Boot.</p>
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
                  {edit?.id === subscriber.id ? (
                    <form className="edit-form" onSubmit={rename}>
                      <Fields values={edit} onChange={setEdit} disabled={saving} prefix="edit-" />
                      <div className="actions">
                        <button
                          className="primary"
                          type="submit"
                          disabled={saving || !isValid(toPayload(edit))}
                        >
                          Сохранить
                        </button>
                        <button type="button" onClick={() => setEdit(null)} disabled={saving}>
                          Отмена
                        </button>
                      </div>
                    </form>
                  ) : (
                    <>
                      <div className="contact-info">
                        <span className="contact-name">{subscriber.surname} {subscriber.name}</span>
                        <span className="contact-phones">
                          {[subscriber.phone1, subscriber.phone2, subscriber.phone3]
                            .filter(Boolean)
                            .join(', ')}
                        </span>
                      </div>
                      <div className="actions">
                        <button
                          type="button"
                          onClick={() => setEdit({
                            id: subscriber.id,
                            surname: subscriber.surname,
                            name: subscriber.name,
                            phone1: subscriber.phone1,
                            phone2: subscriber.phone2,
                            phone3: subscriber.phone3,
                          })}
                          disabled={unavailable}
                          aria-label={'Изменить абонента ' + subscriber.surname}
                        >
                          Изменить
                        </button>
                        <button
                          className="danger"
                          type="button"
                          onClick={() => remove(subscriber.id)}
                          disabled={unavailable}
                          aria-label={'Удалить абонента ' + subscriber.surname}
                        >
                          Удалить
                        </button>
                      </div>
                    </>
                  )}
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