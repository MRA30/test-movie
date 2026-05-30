const API_BASE = 'api';
const MOVIES_API = `${API_BASE}/movies`;
const GENRES_API = `${API_BASE}/genres`;

const state = {
  movies: [],
  genres: [],
  editingId: null,
};

const elements = {
  searchInput: document.getElementById('searchInput'),
  moviesList: document.getElementById('moviesList'),
  movieForm: document.getElementById('movieForm'),
  movieId: document.getElementById('movieId'),
  titleInput: document.getElementById('titleInput'),
  directorInput: document.getElementById('directorInput'),
  summaryInput: document.getElementById('summaryInput'),
  genreOptions: document.getElementById('genreOptions'),
  formTitle: document.getElementById('formTitle'),
  formSubtitle: document.getElementById('formSubtitle'),
  messageBox: document.getElementById('messageBox'),
  saveButton: document.getElementById('saveButton'),
  deleteButton: document.getElementById('deleteButton'),
  newMovieButton: document.getElementById('newMovieButton'),
};

function debounce(fn, delay = 250) {
  let timer;
  return (...args) => {
    clearTimeout(timer);
    timer = setTimeout(() => fn(...args), delay);
  };
}

function showMessage(text, type = 'success') {
  elements.messageBox.textContent = text;
  elements.messageBox.className = `message ${type}`;
  elements.messageBox.classList.remove('hidden');
}

function hideMessage() {
  elements.messageBox.textContent = '';
  elements.messageBox.className = 'message hidden';
}

function renderGenreOptions() {
  elements.genreOptions.innerHTML = state.genres
    .map((genre) => `
      <label class="genre-chip">
        <input type="checkbox" name="genres" value="${genre.id}" />
        <span>${escapeHtml(genre.label)}</span>
      </label>
    `)
    .join('');
}

function selectedGenreIds() {
  return [...document.querySelectorAll('input[name="genres"]:checked')].map((input) => Number(input.value));
}

function setSelectedGenreIds(genreIds = []) {
  document.querySelectorAll('input[name="genres"]').forEach((input) => {
    input.checked = genreIds.includes(Number(input.value));
  });
}

function clearForm() {
  state.editingId = null;
  elements.movieId.value = '';
  elements.movieForm.reset();
  setSelectedGenreIds([]);
  elements.formTitle.textContent = 'Create movie';
  elements.formSubtitle.textContent = 'Fill out the form and save to add a movie.';
  elements.deleteButton.classList.add('hidden');
  hideMessage();
}

function fillForm(movie) {
  state.editingId = movie.id;
  elements.movieId.value = movie.id;
  elements.titleInput.value = movie.title ?? '';
  elements.directorInput.value = movie.director ?? '';
  elements.summaryInput.value = movie.summary ?? '';
  setSelectedGenreIds((movie.genres ?? []).map((genre) => Number(genre.id)));
  elements.formTitle.textContent = `Edit movie #${movie.id}`;
  elements.formSubtitle.textContent = 'Delete is available for the selected movie.';
  elements.deleteButton.classList.remove('hidden');
}

function movieCard(movie) {
  const summary = movie.summary ? `<div class="summary">${escapeHtml(movie.summary)}</div>` : '';
  return `
    <button class="movie-card ${state.editingId === movie.id ? 'active' : ''}" data-id="${movie.id}" type="button">
      <h3>${escapeHtml(movie.title)}</h3>
      <div class="director">${escapeHtml(movie.director)}</div>
      ${summary}
      <div class="genre-list">
        ${(movie.genres ?? []).map((genre) => `<span class="genre-pill">${escapeHtml(genre.label)}</span>`).join('')}
      </div>
    </button>
  `;
}

function renderMovies() {
  if (!state.movies.length) {
    elements.moviesList.innerHTML = '<div class="empty-state">No movies found.</div>';
    return;
  }

  elements.moviesList.innerHTML = state.movies.map(movieCard).join('');
  document.querySelectorAll('.movie-card').forEach((button) => {
    button.addEventListener('click', () => {
      const movie = state.movies.find((item) => String(item.id) === button.dataset.id);
      if (movie) {
        fillForm(movie);
        hideMessage();
      }
    });
  });
}

function escapeHtml(value) {
  return String(value)
    .replaceAll('&', '&amp;')
    .replaceAll('<', '&lt;')
    .replaceAll('>', '&gt;')
    .replaceAll('"', '&quot;')
    .replaceAll("'", '&#39;');
}

async function apiRequest(url, options = {}) {
  const response = await fetch(url, {
    headers: {
      'Content-Type': 'application/json',
      ...(options.headers ?? {}),
    },
    ...options,
  });

  const text = await response.text();
  const payload = text ? safeJsonParse(text) : null;

  if (!response.ok) {
    const message = payload?.message || payload?.error || response.statusText || 'Request failed';
    const fieldErrorsSource = payload?.errors ?? payload?.fieldErrors;
    const fieldErrors = fieldErrorsSource && typeof fieldErrorsSource === 'object'
      ? Object.values(fieldErrorsSource).filter(Boolean).join(', ')
      : '';
    throw new Error(fieldErrors ? `${message}: ${fieldErrors}` : message);
  }

  return payload?.data ?? payload;
}

function safeJsonParse(text) {
  try {
    return JSON.parse(text);
  } catch {
    return null;
  }
}

async function loadMovies() {
  const title = elements.searchInput.value.trim();
  const query = title ? `?title=${encodeURIComponent(title)}` : '';
  state.movies = await apiRequest(`${MOVIES_API}${query}`, { method: 'GET' });
  renderMovies();
}

async function loadGenres() {
  state.genres = await apiRequest(GENRES_API, { method: 'GET' });
  renderGenreOptions();
}

async function saveMovie() {
  hideMessage();
  const isEdit = Boolean(state.editingId);

  const payload = {
    title: elements.titleInput.value.trim(),
    director: elements.directorInput.value.trim(),
    summary: elements.summaryInput.value.trim(),
    genreIds: selectedGenreIds(),
  };

  const method = state.editingId ? 'PUT' : 'POST';
  const url = state.editingId ? `${MOVIES_API}/${state.editingId}` : MOVIES_API;

  const savedMovie = await apiRequest(url, {
    method,
    body: JSON.stringify(payload),
  });

  await loadMovies();
  const current = state.movies.find((movie) => movie.id === savedMovie.id) ?? savedMovie;
  fillForm(current);
  showMessage(isEdit ? 'Movie updated.' : 'Movie created.');
}

async function deleteMovie() {
  if (!state.editingId) {
    return;
  }

  const confirmed = window.confirm('Delete this movie?');
  if (!confirmed) {
    return;
  }

  await apiRequest(`${MOVIES_API}/${state.editingId}`, { method: 'DELETE' });
  showMessage('Movie deleted.');
  clearForm();
  await loadMovies();
}

function init() {
  clearForm();

  elements.saveButton.addEventListener('click', async () => {
    try {
      await saveMovie();
    } catch (error) {
      showMessage(error.message, 'error');
    }
  });

  elements.deleteButton.addEventListener('click', async () => {
    try {
      await deleteMovie();
    } catch (error) {
      showMessage(error.message, 'error');
    }
  });

  elements.newMovieButton.addEventListener('click', clearForm);
  elements.searchInput.addEventListener('input', debounce(async () => {
    try {
      await loadMovies();
    } catch (error) {
      showMessage(error.message, 'error');
    }
  }, 250));

  elements.summaryInput.addEventListener('input', () => {
    if (elements.summaryInput.value.length > 100) {
      elements.summaryInput.value = elements.summaryInput.value.slice(0, 100);
    }
  });

  Promise.all([loadGenres(), loadMovies()]).catch((error) => showMessage(error.message, 'error'));
}

init();


