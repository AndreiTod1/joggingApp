let currentUser = null;
let currentPage = 'login';
let generatedRoutes = [];
let leaderboardInterval = null;
let countdownInterval = null;
let currentWorkout = null;

let authToken = null;
let cities = [];

const API_BASE_URL = 'http://localhost:3001';

document.addEventListener('DOMContentLoaded', function () {
    initializeApp();
    bindEvents();
});

function initializeApp() {
    const savedUser = localStorage.getItem('currentUser');
    if (savedUser) {
        currentUser = JSON.parse(savedUser);
        showPage('dashboard');
        updateWelcomeMessage();
    } else {
        showPage('login');
    }
}

function bindEvents() {
    document.getElementById('loginForm').addEventListener('submit', handleLogin);
    document.getElementById('switchToRegister').addEventListener('click', () => showPage('register'));

    document.getElementById('registerForm').addEventListener('submit', handleRegister);
    document.getElementById('switchToLogin').addEventListener('click', () => showPage('login'));

    document.getElementById('generateRoutes').addEventListener('click', generateRoutes);
    document.getElementById('goToLeaderboard').addEventListener('click', () => showPage('leaderboard'));
    document.getElementById('goToSavedRoutes').addEventListener('click', () => showPage('savedRoutes'));
    document.getElementById('logoutBtn').addEventListener('click', handleLogout);

    document.getElementById('backToDashboardFromLeaderboard').addEventListener('click', () => showPage('dashboard'));
    document.getElementById('refreshLeaderboard').addEventListener('click', loadLeaderboard);
    document.getElementById('logoutBtn3').addEventListener('click', handleLogout);

    document.getElementById('backToDashboard').addEventListener('click', () => showPage('dashboard'));
    document.getElementById('goToWorkoutHistory').addEventListener('click', () => showPage('workoutHistory'));
    document.getElementById('logoutBtn2').addEventListener('click', handleLogout);
    document.getElementById('generateFirstRoute').addEventListener('click', () => showPage('dashboard'));

    document.getElementById('backToSavedRoutes').addEventListener('click', () => showPage('savedRoutes'));
    document.getElementById('refreshWorkoutHistory').addEventListener('click', loadWorkoutHistory);
    document.getElementById('logoutBtn4').addEventListener('click', handleLogout);
    document.getElementById('startFirstWorkout').addEventListener('click', () => showPage('dashboard'));
    document.getElementById('workoutFilter').addEventListener('change', filterWorkouts);
}

function showPage(pageName) {
    const pages = document.querySelectorAll('.page');
    pages.forEach(page => page.classList.remove('active'));

    document.getElementById(pageName + 'Page').classList.add('active');
    currentPage = pageName;

    if (currentPage !== 'leaderboard' && leaderboardInterval) {
        clearInterval(leaderboardInterval);
        clearInterval(countdownInterval);
        leaderboardInterval = null;
        countdownInterval = null;
    }

    if (pageName === 'dashboard') {
        updateWelcomeMessage();
        if (cities.length === 0) {
            loadCities();
        }
    } else if (pageName === 'savedRoutes') {
        loadSavedRoutes();
    } else if (pageName === 'leaderboard') {
        loadLeaderboard();
    } else if (pageName === 'workoutHistory') {
        loadWorkoutHistory();
    }
}

async function handleLogin(e) {
    e.preventDefault();

    const username = document.getElementById('loginUsername').value;
    const password = document.getElementById('loginPassword').value;

    try {
        const response = await fetch('http://localhost:3001/api/auth/login', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ username, password })
        });

        if (!response.ok) {
            const errorData = await response.json();
            throw new Error(errorData.message || 'Autentificare eșuată');
        }

        const data = await response.json();

        console.log(data);

        const token = data.token;
        const userId = data.userId;

        currentUser = {
            username: username,
            token: token,
            id: userId
        };
        localStorage.setItem('currentUser', JSON.stringify(currentUser));

        showToast('Autentificare reușită!', `Bine ai venit, ${username}!`);
        showPage('dashboard');
    } catch (err) {
        showToast('Eroare', err.message, 'error');
    }
}

async function handleRegister(e) {
    e.preventDefault();

    const username = document.getElementById('registerName').value;
    const password = document.getElementById('registerPassword').value;

    try {
        const response = await fetch('http://localhost:3001/api/auth/register', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ username, password })
        });

        if (response.status === 201) {
            showToast('Înregistrare reușită!', 'Acum te poți autentifica cu noile credențiale.');
            showPage('login');
            document.getElementById('registerForm').reset();
        } else if (response.status === 409) {
            const errorData = await response.json();
            showToast('Eroare', errorData.error || 'Username indisponibil', 'error');
        } else if (response.status === 400) {
            const errorData = await response.json();
            const firstError = Object.values(errorData)[0];
            showToast('Eroare', firstError, 'error');
        } else {
            const errorData = await response.json();
            showToast('Eroare', errorData.error || 'Înregistrare eșuată', 'error');
        }
    } catch (err) {
        showToast('Eroare', err.message, 'error');
    }
}

function handleLogout() {
    currentUser = null;
    localStorage.removeItem('currentUser');
    showPage('login');

    if (leaderboardInterval) {
        clearInterval(leaderboardInterval);
        clearInterval(countdownInterval);
        leaderboardInterval = null;
        countdownInterval = null;
        generatedRoutes = [];
        cities = [];
    }

    showPage('login');
    document.getElementById('loginForm').reset();
    document.getElementById('registerForm').reset();

    generatedRoutes = [];
    document.getElementById('generatedRoutesSection').classList.add('hidden');
    document.getElementById('emptyState').style.display = 'block';
}

function updateWelcomeMessage() {
    if (currentUser) {
        document.getElementById('welcomeMessage').textContent = `Bine ai venit, ${currentUser.username}!`;
    }
}

async function loadLeaderboard() {
    const leaderboardTable = document.getElementById('leaderboardTable');
    leaderboardTable.innerHTML = `
        <div class="leaderboard-loading">
            <div class="loading-spinner"></div>
            <p>Se încarcă leaderboard-ul...</p>
        </div>
    `;

    try {
        const response = await fetch(`http://localhost:3001/api/leaderboard`, {
            method: 'GET'
        });

        if (response.ok) {
            const leaderboardData = await response.json();
            displayLeaderboard(leaderboardData);
            updateLastUpdatedTime();
        } else {
            const mockData = generateMockLeaderboardData();
            displayLeaderboard(mockData);
            updateLastUpdatedTime();
        }
    } catch (error) {
        console.error('Leaderboard loading error:', error);
        const mockData = generateMockLeaderboardData();
        displayLeaderboard(mockData);
        updateLastUpdatedTime();
    }
}

function generateMockLeaderboardData() {
    const mockUsers = [
        { username: 'AlexRunner', nr_kilometri: 285.5 },
        { username: 'MariaJogging', nr_kilometri: 242.3 },
        { username: 'IonMaratonist', nr_kilometri: 198.7 },
        { username: 'AnaSports', nr_kilometri: 176.2 },
        { username: 'PetruFast', nr_kilometri: 154.8 },
        { username: 'LuciaSprint', nr_kilometri: 142.1 },
        { username: 'VladFitness', nr_kilometri: 128.9 },
        { username: 'ElenaCross', nr_kilometri: 115.4 },
        { username: 'DanielTrail', nr_kilometri: 98.6 },
        { username: 'SofiaRun', nr_kilometri: 87.3 }
    ];

    return mockUsers.sort((a, b) => b.nr_kilometri - a.nr_kilometri);
}

function displayLeaderboard(data) {
    const leaderboardTable = document.getElementById('leaderboardTable');

    if (!data || data.length === 0) {
        leaderboardTable.innerHTML = `
            <div class="leaderboard-empty">
                <h3>🏃‍♂️ Leaderboard gol</h3>
                <p>Nu există încă alergători înregistrați. Fii primul!</p>
            </div>
        `;
        return;
    }

    const leaderboardHtml = data.map((user, index) => {
        const rank = index + 1;
        const rankClass = rank <= 3 ? `top-${rank}` : 'other';
        const medal = rank === 1 ? '🥇' : rank === 2 ? '🥈' : rank === 3 ? '🥉' : '';

        return `
            <div class="leaderboard-item ${rankClass}">
                <div class="leaderboard-rank ${rankClass}">
                    ${rank}
                </div>
                <div class="leaderboard-user">
                    <div class="leaderboard-username">${user.username}</div>
                    <div class="leaderboard-distance">
                        ${user.totalDistance.toFixed(1)}
                        <span class="unit">km</span>
                    </div>
                </div>
                ${medal ? `<div class="leaderboard-medal">${medal}</div>` : ''}
            </div>
        `;
    }).join('');

    leaderboardTable.innerHTML = `
        <div class="leaderboard-list">
            ${leaderboardHtml}
        </div>
    `;
}

function updateLastUpdatedTime() {
    const now = new Date();
    const timeString = now.toLocaleTimeString('ro-RO', {
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit'
    });

    const lastUpdatedElement = document.getElementById('lastUpdated');
    if (lastUpdatedElement) {
        lastUpdatedElement.textContent = `Ultima actualizare: ${timeString}`;
    }
}

async function loadCities() {
    const citySelect = document.getElementById('citySelect');
    citySelect.innerHTML = '<option value="">Se incarca orasale...</option>';
    citySelect.disabled = true;

    try {
        const response = await fetch(`http://localhost:3001/api/cities`, {
            method: 'GET'
        });

        if (response.ok) {
            const cities = await response.json();
            citySelect.innerHTML = '<option value="">Selecteaza un oras</option>';

            cities.forEach(city => {
                const option = document.createElement('option');
                option.value = city.id;
                option.textContent = city.name;
                citySelect.appendChild(option);
            });

            citySelect.disabled = false;
        } else {
            showToast('Eroare', 'Nu se pot incarca orasele!', 'error');
            citySelect.innerHTML = '<option value="">Eroare la incarcare</option>';
        }
    } catch (error) {
        console.error('Cities loading error:', error);
        showToast('Eroare', 'Nu se poate conecta la server pentru orase!', 'error');
        citySelect.innerHTML = '<option value="">Eroare la incarcare</option>';
    }
}

async function generateRoutes() {
    const distanceInput = parseFloat(document.getElementById('distanceInput').value);
    const cityId = parseInt(document.getElementById('citySelect').value, 10);

    if (!distanceInput || distanceInput < 1) {
        showToast('Eroare', 'Vă rog introduceți o distanță validă (min 1 m)!', 'error');
        return;
    }
    if (!cityId || cityId < 1) {
        showToast('Eroare', 'Vă rog selectați un oraș!', 'error');
        return;
    }

    const savedCurrentUser = JSON.parse(localStorage.getItem('currentUser') || 'null');
    if (!savedCurrentUser || !savedCurrentUser.token) {
        showToast('Eroare', 'Trebuie să fii autentificat ca să generezi rute.', 'error');
        return;
    }

    try {
        const url = `http://localhost:3001/api/cycles?distance=${distanceInput}`;//&city_id=${cityId}`;
        const response = await fetch(url, {
            method: 'GET',
            headers: {
                'Authorization': `Bearer ${savedCurrentUser.token}`
            }
        });

        if (!response.ok) {
            if (response.status === 401 || response.status === 403) {
                throw new Error('Token invalid sau expirat. Reautentifică-te.');
            } else {
                const errData = await response.json().catch(() => ({}));
                throw new Error(errData.error || 'Eroare la generarea rutei.');
            }
        }

        const cycleList = await response.json();
        console.log(cycleList);

        if (!Array.isArray(cycleList) || cycleList.length === 0) {
            showToast('Info', 'Nu s-a găsit nicio rută pentru parametrii dați.', 'info');
            generatedRoutes = [];
            displayGeneratedRoutes();
            return;
        }

        generatedRoutes = cycleList.map(cycleData => {
            const pathIds = Array.isArray(cycleData.nodeIds) ? cycleData.nodeIds : [];
            const locationsList = Array.isArray(cycleData.locationNames) ? cycleData.locationNames : [];
            totalDistance = typeof cycleData.totalDistance === 'number' ? cycleData.totalDistance : 0;

            return {
                id: Date.now() + Math.random(),
                name: locationsList.length > 0 ? locationsList[0] : 'Ruta generată',
                totalLength: totalDistance,
                path: pathIds,
                locations: locationsList,
                difficulty: 'Mediu',
                estimatedTime: Math.round(cycleData.totalDistance / 10 * 60/1000)
            };
        });

        displayGeneratedRoutes();
        showToast('Rută generată!', `Au fost generate ${generatedRoutes.length} rute.`);
    } catch (err) {
        console.error('generateRoutes error:', err);
        showToast('Eroare', err.message, 'error');
        generatedRoutes = [];
        displayGeneratedRoutes();
    }
}

function displayGeneratedRoutes() {
    const routesGrid = document.getElementById('routesGrid');
    const routesSection = document.getElementById('generatedRoutesSection');
    const emptyState = document.getElementById('emptyState');
    const routesTitle = document.getElementById('routesTitle');

    if (routesGrid) {
        routesGrid.innerHTML = '';
    }

    if (!Array.isArray(generatedRoutes) || generatedRoutes.length === 0) {
        if (routesSection) {
            routesSection.classList.add('hidden');
        }
        if (emptyState) {
            emptyState.style.display = 'block';
        }
        return;
    }

    if (emptyState) {
        emptyState.style.display = 'none';
    }
    if (routesSection) {
        routesSection.classList.remove('hidden');
    }
    if (routesTitle) {
        routesTitle.textContent = `Rute Generate (${generatedRoutes.length})`;
    }

    generatedRoutes.forEach(route => {
        let routeCard;
        try {
            routeCard = createRouteCard(route, {
                showSaveButton: true,
                onSave: () => saveRoute(route)
            });
        } catch (e) {
            console.warn('createRouteCard a eșuat, creez un card simplu:', e);
            routeCard = document.createElement('div');
            routeCard.className = 'route-card-fallback';
            routeCard.innerHTML = `
                <h4>${route.name}</h4>
                <p>Distanță: ${route.totalLength.toFixed(1)} m</p>
                <p>Estimare timp: ${route.estimatedTime} min</p>
            `;
        }
        if (routesGrid && routeCard) {
            routesGrid.appendChild(routeCard);
        }
    });
}

function createRouteCard(route, options = {}) {
    const card = document.createElement('div');
    card.className = 'route-card';

    const difficultyClass = getDifficultyClass(route.difficulty);
    const savedDateHtml = options.savedAt
        ? `<div class="saved-date">Salvată pe: ${formatDate(options.savedAt)}</div>`
        : '';

    card.innerHTML = `
        <div class="route-header">
          <h3 class="route-title">${route.name}</h3>
          <span class="badge ${difficultyClass}">${route.difficulty}</span>
        </div>
        <div class="route-stats">
          <div class="stat-item">
            <div class="stat-label">Distanță:</div>
            <div class="stat-value distance">${route.totalLength} m</div>
          </div>
          <div class="stat-item">
            <div class="stat-label">Timp estimat:</div>
            <div class="stat-value time">${route.estimatedTime} min</div>
          </div>
        </div>
        ${savedDateHtml}
        <div class="route-locations">
          <h4>Traseu:</h4>
          <div class="locations-list">${route.locations.join(' → ')}</div>
        </div>
        <div class="route-actions"></div>
    `;

    const actionsContainer = card.querySelector('.route-actions');

    if (options.showWorkoutButton) {
        const workoutBtn = document.createElement('button');
        workoutBtn.className = 'btn btn-success';
        workoutBtn.innerHTML = '🏃‍♂️ Start Workout';
        workoutBtn.addEventListener('click', () => options.onWorkout());
        actionsContainer.appendChild(workoutBtn);
    }

    if (options.showSaveButton) {
        const saveBtn = document.createElement('button');
        saveBtn.className = 'btn btn-outline-primary';
        saveBtn.innerHTML = '💾 Salvează Ruta';
        saveBtn.addEventListener('click', () => options.onSave());
        actionsContainer.appendChild(saveBtn);
    }

    if (options.showDeleteButton) {
        const deleteBtn = document.createElement('button');
        deleteBtn.className = 'btn btn-outline-danger';
        deleteBtn.innerHTML = '🗑️ Șterge Ruta';
        deleteBtn.addEventListener('click', () => options.onDelete());
        actionsContainer.appendChild(deleteBtn);
    }

    return card;
}

function getDifficultyClass(difficulty) {
    switch (difficulty) {
        case 'Ușor':
            return 'badge-easy';
        case 'Mediu':
            return 'badge-medium';
        case 'Dificil':
            return 'badge-hard';
        default:
            return 'badge-easy';
    }
}

function formatDate(dateString) {
    if (!dateString) return '';
    const date = new Date(dateString);
    return date.toLocaleDateString('ro-RO', {
        day: '2-digit',
        month: '2-digit',
        year: 'numeric'
    });
}

function saveRoute(route) {
    const savedCurrentUser = JSON.parse(localStorage.getItem('currentUser') || 'null');
    if (!savedCurrentUser || !savedCurrentUser.token) {
        showToast('Eroare', 'Trebuie să fii autentificat ca să salvezi ruta.', 'error');
        return;
    }
    console.log(savedCurrentUser);

    if (!Array.isArray(route.path) || route.path.length === 0) {
        showToast('Eroare', 'Nu există un traseu de salvat (path invalid).', 'error');
        return;
    }

    const saveRouteDto = {
        userId: savedCurrentUser.id,
        name: route.name,
        totalLength: route.totalLength,
        path: route.path
    };

    fetch('http://localhost:3001/api/routes', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${savedCurrentUser.token}`
        },
        body: JSON.stringify(saveRouteDto)
    })
        .then(res => {
            if (!res.ok) {
                return res.json().then(errData => {
                    throw new Error(errData.error || 'Nu s-a putut salva ruta.');
                });
            }
            return res.json();
        })
        .then(savedRoute => {
            showToast('Rută salvată!', `${route.name} a fost salvată cu succes.`);
        })
        .catch(err => {
            showToast('Eroare', err.message, 'error');
        });
}

async function loadSavedRoutes() {
    const savedCurrentUser = JSON.parse(localStorage.getItem('currentUser') || 'null');
    if (!savedCurrentUser || !savedCurrentUser.token) {
        showToast('Eroare', 'Trebuie să fii autentificat ca să vezi rutele salvate.', 'error');
        return;
    }

    try {
        const routesResponse = await fetch('http://localhost:3001/api/routes', {
            method: 'GET',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${savedCurrentUser.token}`
            }
        });

        if (!routesResponse.ok) {
            if (routesResponse.status === 401 || routesResponse.status === 403) {
                throw new Error('Token invalid sau expirat. Reautentifică-te.');
            } else {
                const errData = await routesResponse.json();
                throw new Error(errData.error || 'Nu am putut încărca rutele salvate.');
            }
        }

        const savedRoutes = await routesResponse.json();
        savedRoutesData = savedRoutes;

        let totalDistance = 0;
        try {
            const distanceResponse = await fetch('http://localhost:3000/api/user/distance', {
                method: 'GET',
                headers: {
                    'Content-Type': 'application/json',
                    'Authorization': `Bearer ${savedCurrentUser.token}`
                }
            });

            if (distanceResponse.ok) {
                const distanceData = await distanceResponse.json();
                totalDistance = distanceData.totalDistance || 0;
            } else {
                totalDistance = savedRoutes.reduce((sum, r) => sum + r.totalLength, 0);
            }
        } catch (distanceError) {
            console.warn('Nu am putut obține distanța din baza de date, folosesc calculul din rute:', distanceError);
            totalDistance = savedRoutes.reduce((sum, r) => sum + r.totalLength, 0);
        }

        const workoutResponse = await fetch(`http://localhost:3000/api/workouts/user`, {
            method: 'GET',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${savedCurrentUser.token}`
            }
        });

        let workouts = [];
        if (workoutResponse.ok) {
            workouts = await workoutResponse.json();
        } else {
            workouts = JSON.parse(localStorage.getItem(`workouts_${currentUser.username}`) || '[]');
        }

        const totalRoutes = savedRoutes.length;
        const totalWorkouts = workouts.length;

        document.getElementById('totalRoutes').textContent = totalRoutes;
        document.getElementById('totalDistance').textContent = totalDistance.toFixed(1);
        document.getElementById('totalWorkouts').textContent = totalWorkouts;

        const savedRoutesGrid = document.getElementById('savedRoutesGrid');
        const savedEmptyState = document.getElementById('savedEmptyState');
        savedRoutesGrid.innerHTML = '';

        if (savedRoutes.length > 0) {
            savedEmptyState.classList.add('hidden');

            savedRoutes.forEach(route => {
                const routeObj = {
                    id:            route.id,
                    name:          route.name,
                    totalLength:   route.totalLength,
                    locations:     route.locationNames,
                    difficulty:    'Mediu',
                    estimatedTime: Math.round(route.totalLength / 10 * 60/1000),
                    savedAt:       route.createdAt
                };

                const routeCard = createRouteCard(routeObj, {
                    showDeleteButton: true,
                    showWorkoutButton: true,
                    savedAt: routeObj.savedAt,
                    onDelete: () => deleteRoute(routeObj.id),
                    onWorkout: () => completeWorkout(routeObj.id)
                });
                savedRoutesGrid.appendChild(routeCard);
            });
        } else {
            savedEmptyState.classList.remove('hidden');
        }
    } catch (err) {
        showToast('Eroare', err.message, 'error');
    }
}

function deleteRoute(routeId) {
    const savedCurrentUser = JSON.parse(localStorage.getItem('currentUser') || 'null');
    if (!savedCurrentUser || !savedCurrentUser.token) {
        showToast('Eroare', 'Trebuie să fii autentificat ca să ștergi ruta.', 'error');
        return;
    }

    fetch(`http://localhost:3001/api/routes/${routeId}`, {
        method: 'DELETE',
        headers: { 'Authorization': `Bearer ${savedCurrentUser.token}` }
    })
        .then(res => {
            if (!res.ok) throw new Error('Nu s-a putut șterge ruta.');
            showToast('Rută ștearsă!', 'Ruta a fost eliminată din lista ta.');
            loadSavedRoutes();
        })
        .catch(err => {
            showToast('Eroare', err.message, 'error');
        });
}

async function completeWorkout(routeId) {
    const savedCurrentUser = JSON.parse(localStorage.getItem('currentUser') || 'null');
    if (!savedCurrentUser || !savedCurrentUser.token) {
        showToast('Eroare', 'Trebuie să fii autentificat ca să completezi workout-ul.', 'error');
        return;
    }

    const savedRoute = savedRoutesData.find(r => r.id === routeId);
    if (!savedRoute) {
        showToast('Eroare', 'Ruta nu a fost găsită.', 'error');
        return;
    }

    const duration = Math.round(savedRoute.totalLength * 0.006 + Math.random() * 5);

    const workoutRequest = {
        userId: savedCurrentUser.id,
        distance: savedRoute.totalLength,
        duration: duration
    };

    try {
        const response = await fetch('http://localhost:3000/api/workouts', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${savedCurrentUser.token}`
            },
            body: JSON.stringify(workoutRequest)
        });

        if (response.ok) {
            showToast(
                'Workout înregistrat!',
                `Felicitări! Ai completat ${savedRoute.name} (${savedRoute.totalLength.toFixed(1)} m, ${duration} min).`
            );

            const key = `workouts_${savedCurrentUser.id}`;
            const existing = JSON.parse(localStorage.getItem(key) || '[]');
            existing.push({
                distance: savedRoute.totalLength,
                duration: duration,
                date: new Date().toISOString()
            });
            localStorage.setItem(key, JSON.stringify(existing));

            if (currentPage === 'savedRoutes') {
                loadSavedRoutes();
            }
        } else {
            const errData = await response.json().catch(() => ({}));
            throw new Error(errData.error || 'Nu s-a putut înregistra workout-ul.');
        }
    } catch (err) {
        showToast('Eroare', err.message, 'error');
    }
}

async function loadWorkoutHistory() {
    const workoutTimeline = document.getElementById('workoutTimeline');
    const workoutEmptyState = document.getElementById('workoutHistoryEmptyState');
    const savedCurrentUser = JSON.parse(localStorage.getItem('currentUser') || 'null');

    workoutTimeline.innerHTML = `
        <div class="workout-loading">
            <div class="loading-spinner"></div>
            <p>Se încarcă istoricul antrenamentelor...</p>
        </div>
    `;

    try {
        const response = await fetch(`http://localhost:3000/api/workouts/user`, {
            method: 'GET',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${savedCurrentUser.token}`
            }
        });

        let workouts = [];
        if (response.ok) {
            workouts = await response.json();
        } else {
            workouts = JSON.parse(localStorage.getItem(`workouts_${currentUser.username}`) || '[]');
        }

        updateWorkoutStats(workouts);

        if (workouts.length > 0) {
            displayWorkouts(workouts);
            workoutEmptyState.classList.add('hidden');
        } else {
            workoutTimeline.innerHTML = '';
            workoutEmptyState.classList.remove('hidden');
        }
    } catch (error) {
        console.error('Error loading workout history:', error);
        const workouts = JSON.parse(localStorage.getItem(`workouts_${currentUser.username}`) || '[]');
        updateWorkoutStats(workouts);

        if (workouts.length > 0) {
            displayWorkouts(workouts);
            workoutEmptyState.classList.add('hidden');
        } else {
            workoutTimeline.innerHTML = '';
            workoutEmptyState.classList.remove('hidden');
        }
    }
}

function updateWorkoutStats(workouts) {
    const totalCount = workouts.length;
    const totalTime = workouts.reduce((sum, workout) => sum + (workout.duration || 0), 0);
    const averageDuration = totalCount > 0 ? Math.round(totalTime / totalCount) : 0;
    const streak = calculateWorkoutStreak(workouts);

    document.getElementById('totalWorkoutCount').textContent = totalCount;
    document.getElementById('totalWorkoutTime').textContent = totalTime;
    document.getElementById('averageWorkoutDuration').textContent = averageDuration;
    document.getElementById('workoutStreak').textContent = streak;
}

function calculateWorkoutStreak(workouts) {
    if (workouts.length === 0) return 0;

    const sortedWorkouts = workouts.sort((a, b) => {
        const dateA = new Date(a.completedAt || a.date);
        const dateB = new Date(b.completedAt || b.date);
        return dateB - dateA;
    });

    let streak = 0;
    let currentDate = new Date();
    currentDate.setHours(0, 0, 0, 0);

    for (const workout of sortedWorkouts) {
        const workoutDate = new Date(workout.completedAt || workout.date);
        workoutDate.setHours(0, 0, 0, 0);

        const diffDays = Math.floor((currentDate - workoutDate) / (1000 * 60 * 60 * 24));

        if (diffDays === streak) {
            streak++;
        } else if (diffDays === streak + 1) {
            streak++;
        } else {
            break;
        }
    }

    return streak;
}

function displayWorkouts(workouts) {
    const workoutTimeline = document.getElementById('workoutTimeline');

    const sortedWorkouts = workouts.sort((a, b) => {
        const dateA = new Date(a.completedAt || a.date);
        const dateB = new Date(b.completedAt || b.date);
        return dateB - dateA;
    });

    const workoutsHtml = sortedWorkouts.map(workout => {
        const workoutDate = new Date(workout.completedAt || workout.date);
        const day = workoutDate.getDate();
        const month = workoutDate.toLocaleDateString('ro-RO', { month: 'short' });
        const time = workoutDate.toLocaleTimeString('ro-RO', {
            hour: '2-digit',
            minute: '2-digit'
        });

        return `
            <div class="workout-item">
                <div class="workout-date">
                    <div class="workout-date-day">${day}</div>
                    <div class="workout-date-month">${month}</div>
                </div>
                <div class="workout-details">
                    <div class="workout-stats">
                        <div class="workout-duration">
                            <div class="workout-duration-icon">⏱️</div>
                            <div class="workout-duration-text">${workout.duration || 0}</div>
                            <div class="workout-duration-unit">min</div>
                        </div>
                        <div class="workout-distance">
                            <div class="workout-distance-icon">📏</div>
                            <div class="workout-distance-text">${workout.distance || 0}</div>
                            <div class="workout-distance-unit">m</div>
                        </div>
                    </div>

                    <div class="workout-time">
                        🕐 ${time}
                    </div>
                    ${workout.routeName ? `
                        <div class="workout-badge">
                            ${workout.routeName}
                        </div>
                    ` : ''}
                </div>
            </div>
        `;
    }).join('');

    workoutTimeline.innerHTML = workoutsHtml;
}

function filterWorkouts() {
    const filter = document.getElementById('workoutFilter').value;
    const workouts = JSON.parse(localStorage.getItem(`workouts_${currentUser.username}`) || '[]');

    let filteredWorkouts = workouts;
    const now = new Date();

    switch (filter) {
        case 'week':
            const oneWeekAgo = new Date(now.getTime() - 7 * 24 * 60 * 60 * 1000);
            filteredWorkouts = workouts.filter(workout => {
                const workoutDate = new Date(workout.completedAt || workout.date);
                return workoutDate >= oneWeekAgo;
            });
            break;
        case 'month':
            const oneMonthAgo = new Date(now.getFullYear(), now.getMonth() - 1, now.getDate());
            filteredWorkouts = workouts.filter(workout => {
                const workoutDate = new Date(workout.completedAt || workout.date);
                return workoutDate >= oneMonthAgo;
            });
            break;
        case 'year':
            const oneYearAgo = new Date(now.getFullYear() - 1, now.getMonth(), now.getDate());
            filteredWorkouts = workouts.filter(workout => {
                const workoutDate = new Date(workout.completedAt || workout.date);
                return workoutDate >= oneYearAgo;
            });
            break;
        default:
            break;
    }

    updateWorkoutStats(filteredWorkouts);
    displayWorkouts(filteredWorkouts);

    const workoutTimeline = document.getElementById('workoutTimeline');
    const workoutEmptyState = document.getElementById('workoutHistoryEmptyState');

    if (filteredWorkouts.length === 0) {
        workoutTimeline.innerHTML = '';
        workoutEmptyState.classList.remove('hidden');
    } else {
        workoutEmptyState.classList.add('hidden');
    }
}

function showToast(title, description, type = 'success') {
    const toastContainer = document.getElementById('toastContainer');

    const toast = document.createElement('div');
    toast.className = `toast ${type === 'error' ? 'error' : ''}`;

    toast.innerHTML = `
        <div class="toast-title">${title}</div>
        <div class="toast-description">${description}</div>
    `;

    toastContainer.appendChild(toast);

    setTimeout(() => {
        if (toast.parentNode) {
            toast.parentNode.removeChild(toast);
        }
    }, 4000);
}
