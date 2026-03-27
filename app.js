// === Moje Ciele - Goal Countdown App ===

const STORAGE_KEY = 'mojeCiele';

// Default goals
const DEFAULT_GOALS = [
    {
        id: 'clients',
        name: 'Získať 10 klientov pre webstránky',
        category: 'Pracovný',
        color: 'work',
        target: 10,
        current: 0,
        unit: 'klientov',
        unitSingular: 'klient',
        type: 'increment', // click +1
        log: []
    },
    {
        id: 'testop',
        name: 'Získať 50 platiacich firiem v Testop',
        category: 'Pracovný',
        color: 'pro',
        target: 50,
        current: 0,
        unit: 'firiem',
        unitSingular: 'firma',
        type: 'increment',
        log: []
    },
    {
        id: 'kcal',
        name: 'Spáliť 70 000 kcal',
        category: 'Osobný',
        color: 'personal',
        target: 70000,
        current: 0,
        unit: 'kcal',
        unitSingular: 'kcal',
        type: 'log', // manual input
        log: []
    },
    {
        id: 'kockaci',
        name: 'Získať 10 000€ pre Kockáčov',
        category: 'Profesionálny',
        color: 'money',
        target: 10000,
        current: 0,
        unit: '€',
        unitSingular: '€',
        type: 'log',
        log: []
    }
];

// Calculate deadline: 100 days from today (on first run)
function getDefaultDeadline() {
    const d = new Date();
    d.setDate(d.getDate() + 100);
    return d.toISOString().split('T')[0];
}

// === State ===
let state = loadState();

function loadState() {
    try {
        const saved = localStorage.getItem(STORAGE_KEY);
        if (saved) {
            const parsed = JSON.parse(saved);
            // Ensure all goals exist
            if (parsed.goals && parsed.goals.length > 0) {
                return parsed;
            }
        }
    } catch (e) { /* ignore */ }
    return {
        goals: JSON.parse(JSON.stringify(DEFAULT_GOALS)),
        deadline: getDefaultDeadline(),
        startDate: new Date().toISOString().split('T')[0]
    };
}

function saveState() {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
}

// === Helpers ===
function getDaysLeft() {
    const now = new Date();
    now.setHours(0, 0, 0, 0);
    const deadline = new Date(state.deadline);
    deadline.setHours(0, 0, 0, 0);
    const diff = deadline - now;
    return Math.max(0, Math.ceil(diff / (1000 * 60 * 60 * 24)));
}

function getTotalDays() {
    const start = new Date(state.startDate);
    start.setHours(0, 0, 0, 0);
    const deadline = new Date(state.deadline);
    deadline.setHours(0, 0, 0, 0);
    return Math.max(1, Math.ceil((deadline - start) / (1000 * 60 * 60 * 24)));
}

function formatNumber(n) {
    if (n >= 10000) {
        return n.toLocaleString('sk-SK');
    }
    return n.toString();
}

function getRemaining(goal) {
    return Math.max(0, goal.target - goal.current);
}

function getPercent(goal) {
    return Math.min(100, Math.round((goal.current / goal.target) * 100));
}

function getDailyNeeded(goal) {
    const days = getDaysLeft();
    if (days <= 0) return getRemaining(goal);
    const remaining = getRemaining(goal);
    return remaining / days;
}

function formatDaily(goal) {
    const daily = getDailyNeeded(goal);
    if (goal.id === 'kcal') return Math.round(daily).toLocaleString('sk-SK');
    if (goal.id === 'kockaci') return daily.toFixed(0) + '€';
    return daily.toFixed(1);
}

function formatDate(iso) {
    const d = new Date(iso);
    return d.toLocaleDateString('sk-SK', { day: 'numeric', month: 'short', hour: '2-digit', minute: '2-digit' });
}

// === Navigation ===
let currentView = 'main';
let currentGoalId = null;

function showScreen(name) {
    document.querySelectorAll('.screen').forEach(s => s.classList.remove('active'));
    document.getElementById(name + '-screen').classList.add('active');
    currentView = name;

    // Update nav buttons across all navs
    document.querySelectorAll('.nav-btn').forEach(btn => {
        btn.classList.toggle('active', btn.dataset.view === name);
    });
}

document.querySelectorAll('.nav-btn').forEach(btn => {
    btn.addEventListener('click', () => {
        const view = btn.dataset.view;
        showScreen(view);
        if (view === 'main') renderGoals();
        if (view === 'widget') renderWidget();
        if (view === 'settings') renderSettings();
    });
});

// === Main Screen ===
function renderGoals() {
    const list = document.getElementById('goals-list');
    const daysLeft = getDaysLeft();
    const totalDays = getTotalDays();
    const elapsed = totalDays - daysLeft;
    const progress = Math.min(100, (elapsed / totalDays) * 100);

    document.getElementById('days-left').textContent = `${daysLeft} dní zostáva`;
    document.getElementById('deadline-fill').style.width = progress + '%';

    list.innerHTML = state.goals.map(goal => {
        const remaining = getRemaining(goal);
        const percent = getPercent(goal);
        const daily = formatDaily(goal);
        const unit = goal.unit;

        return `
            <div class="goal-card" data-color="${goal.color}" data-id="${goal.id}">
                <div class="goal-top">
                    <span class="goal-category">${goal.category}</span>
                </div>
                <div class="goal-name">${goal.name}</div>
                <div>
                    <span class="goal-remaining">${formatNumber(remaining)}</span>
                    <span class="goal-remaining-unit">${unit} zostáva</span>
                </div>
                <div class="goal-progress-bar">
                    <div class="goal-progress-fill" style="width:${percent}%"></div>
                </div>
                <div class="goal-bottom">
                    <span>${percent}% splnené</span>
                    <span>${daily} / deň</span>
                </div>
            </div>
        `;
    }).join('');

    list.querySelectorAll('.goal-card').forEach(card => {
        card.addEventListener('click', () => {
            currentGoalId = card.dataset.id;
            showDetail(currentGoalId);
        });
    });
}

// === Detail Screen ===
function showDetail(goalId) {
    const goal = state.goals.find(g => g.id === goalId);
    if (!goal) return;

    currentGoalId = goalId;
    const remaining = getRemaining(goal);
    const percent = getPercent(goal);
    const circumference = 2 * Math.PI * 90;

    document.getElementById('detail-title').textContent = goal.name;
    document.getElementById('detail-remaining').textContent = formatNumber(remaining);
    document.getElementById('detail-unit').textContent = goal.unit;
    document.getElementById('detail-percent').textContent = percent + '%';
    document.getElementById('detail-done').textContent = formatNumber(goal.current);
    document.getElementById('detail-target').textContent = formatNumber(goal.target);
    document.getElementById('detail-daily').textContent = formatDaily(goal);

    const ring = document.getElementById('detail-ring-progress');
    const colorMap = {
        work: '#6c5ce7',
        personal: '#00cec9',
        pro: '#fd79a8',
        money: '#fdcb6e'
    };
    ring.style.stroke = colorMap[goal.color];
    ring.style.strokeDasharray = circumference;
    ring.style.strokeDashoffset = circumference - (percent / 100) * circumference;

    // Show appropriate input section
    const logSection = document.getElementById('detail-log-section');
    const incSection = document.getElementById('detail-increment-section');

    if (goal.type === 'log') {
        logSection.classList.remove('hidden');
        incSection.classList.add('hidden');
        document.getElementById('log-unit-label').textContent = goal.unit;
        document.getElementById('log-input').value = '';
        renderLogHistory(goal);
    } else {
        logSection.classList.add('hidden');
        incSection.classList.remove('hidden');
        document.getElementById('increment-label').textContent = '+1 ' + goal.unitSingular;
        renderIncrementHistory(goal);
    }

    showScreen('detail');
}

function renderLogHistory(goal) {
    const container = document.getElementById('log-history');
    const sorted = [...goal.log].reverse();
    container.innerHTML = sorted.map((entry, i) => `
        <div class="log-entry">
            <span class="log-entry-value">+${formatNumber(entry.value)} ${goal.unit}</span>
            <span class="log-entry-date">${formatDate(entry.date)}</span>
            <button class="log-entry-delete" data-idx="${goal.log.length - 1 - i}">zmazať</button>
        </div>
    `).join('');

    container.querySelectorAll('.log-entry-delete').forEach(btn => {
        btn.addEventListener('click', (e) => {
            e.stopPropagation();
            const idx = parseInt(btn.dataset.idx);
            const entry = goal.log[idx];
            goal.current -= entry.value;
            if (goal.current < 0) goal.current = 0;
            goal.log.splice(idx, 1);
            saveState();
            showDetail(goal.id);
        });
    });
}

function renderIncrementHistory(goal) {
    const container = document.getElementById('increment-history');
    const sorted = [...goal.log].reverse();
    container.innerHTML = sorted.map((entry, i) => `
        <div class="log-entry">
            <span class="log-entry-value">+${entry.value} ${goal.unitSingular}</span>
            <span class="log-entry-date">${formatDate(entry.date)}</span>
            <button class="log-entry-delete" data-idx="${goal.log.length - 1 - i}">zmazať</button>
        </div>
    `).join('');

    container.querySelectorAll('.log-entry-delete').forEach(btn => {
        btn.addEventListener('click', (e) => {
            e.stopPropagation();
            const idx = parseInt(btn.dataset.idx);
            const entry = goal.log[idx];
            goal.current -= entry.value;
            if (goal.current < 0) goal.current = 0;
            goal.log.splice(idx, 1);
            saveState();
            showDetail(goal.id);
        });
    });
}

// Log button (kcal, money)
document.getElementById('log-btn').addEventListener('click', () => {
    const goal = state.goals.find(g => g.id === currentGoalId);
    if (!goal) return;
    const input = document.getElementById('log-input');
    const value = parseFloat(input.value);
    if (!value || value <= 0) return;

    goal.current += value;
    goal.log.push({ value, date: new Date().toISOString() });
    saveState();
    input.value = '';
    showDetail(goal.id);
});

// Increment button (+1)
document.getElementById('increment-btn').addEventListener('click', () => {
    const goal = state.goals.find(g => g.id === currentGoalId);
    if (!goal) return;

    goal.current += 1;
    goal.log.push({ value: 1, date: new Date().toISOString() });
    saveState();

    // Quick visual feedback
    const btn = document.getElementById('increment-btn');
    btn.style.background = 'var(--accent-work)';
    setTimeout(() => { btn.style.background = ''; }, 200);

    showDetail(goal.id);
});

// Back button
document.getElementById('back-btn').addEventListener('click', () => {
    showScreen('main');
    renderGoals();
});

// === Widget Screen ===
function renderWidget() {
    const daysLeft = getDaysLeft();
    document.getElementById('widget-days').textContent = daysLeft + ' dní';

    const container = document.getElementById('widget-goals');
    const colorMap = {
        work: '#6c5ce7',
        personal: '#00cec9',
        pro: '#fd79a8',
        money: '#fdcb6e'
    };

    container.innerHTML = state.goals.map(goal => {
        const remaining = getRemaining(goal);
        const percent = getPercent(goal);
        const circumference = 2 * Math.PI * 18;
        const offset = circumference - (percent / 100) * circumference;
        const color = colorMap[goal.color];

        return `
            <div class="widget-goal">
                <svg class="widget-goal-ring" viewBox="0 0 48 48">
                    <circle cx="24" cy="24" r="18" fill="none" stroke="rgba(255,255,255,0.06)" stroke-width="4"/>
                    <circle cx="24" cy="24" r="18" fill="none" stroke="${color}" stroke-width="4" stroke-linecap="round"
                        stroke-dasharray="${circumference}" stroke-dashoffset="${offset}" transform="rotate(-90 24 24)"/>
                </svg>
                <div class="widget-goal-info">
                    <div class="widget-goal-name">${goal.name}</div>
                    <span class="widget-goal-value">${formatNumber(remaining)}</span>
                    <span class="widget-goal-unit">${goal.unit}</span>
                </div>
            </div>
        `;
    }).join('');
}

// === Wallpaper Generator ===
document.getElementById('generate-wallpaper').addEventListener('click', generateWallpaper);

function generateWallpaper() {
    const canvas = document.getElementById('wallpaper-canvas');
    // Phone wallpaper dimensions
    const w = 1170;
    const h = 2532;
    canvas.width = w;
    canvas.height = h;
    const ctx = canvas.getContext('2d');

    // Background gradient
    const grad = ctx.createLinearGradient(0, 0, 0, h);
    grad.addColorStop(0, '#0a0a14');
    grad.addColorStop(0.5, '#0f0f1e');
    grad.addColorStop(1, '#0a0a14');
    ctx.fillStyle = grad;
    ctx.fillRect(0, 0, w, h);

    // Subtle grid pattern
    ctx.strokeStyle = 'rgba(255,255,255,0.015)';
    ctx.lineWidth = 1;
    for (let x = 0; x < w; x += 60) {
        ctx.beginPath();
        ctx.moveTo(x, 0);
        ctx.lineTo(x, h);
        ctx.stroke();
    }
    for (let y = 0; y < h; y += 60) {
        ctx.beginPath();
        ctx.moveTo(0, y);
        ctx.lineTo(w, y);
        ctx.stroke();
    }

    const daysLeft = getDaysLeft();
    const colorMap = {
        work: '#6c5ce7',
        personal: '#00cec9',
        pro: '#fd79a8',
        money: '#fdcb6e'
    };

    // Title - positioned for lock screen (below clock area)
    const startY = 750;
    ctx.fillStyle = '#ffffff';
    ctx.font = '700 52px -apple-system, system-ui, sans-serif';
    ctx.textAlign = 'center';
    ctx.fillText('Moje Ciele', w / 2, startY);

    ctx.fillStyle = 'rgba(255,255,255,0.4)';
    ctx.font = '600 32px -apple-system, system-ui, sans-serif';
    ctx.fillText(`${daysLeft} dní zostáva`, w / 2, startY + 50);

    // Goals
    let y = startY + 130;
    state.goals.forEach(goal => {
        const remaining = getRemaining(goal);
        const percent = getPercent(goal);
        const color = colorMap[goal.color];

        // Card background
        const cardX = 80;
        const cardW = w - 160;
        const cardH = 220;
        const cardR = 32;

        ctx.fillStyle = 'rgba(255,255,255,0.04)';
        roundRect(ctx, cardX, y, cardW, cardH, cardR);
        ctx.fill();

        // Left color bar
        ctx.fillStyle = color;
        roundRect(ctx, cardX, y, 8, cardH, { tl: cardR, bl: cardR, tr: 0, br: 0 });
        ctx.fill();

        // Category
        ctx.fillStyle = 'rgba(255,255,255,0.35)';
        ctx.font = '600 22px -apple-system, system-ui, sans-serif';
        ctx.textAlign = 'left';
        ctx.fillText(goal.category.toUpperCase(), cardX + 36, y + 45);

        // Name
        ctx.fillStyle = 'rgba(255,255,255,0.7)';
        ctx.font = '600 28px -apple-system, system-ui, sans-serif';
        ctx.fillText(goal.name, cardX + 36, y + 85);

        // Big number
        ctx.fillStyle = '#ffffff';
        ctx.font = '800 64px -apple-system, system-ui, sans-serif';
        ctx.fillText(formatNumber(remaining), cardX + 36, y + 165);

        // Unit
        ctx.fillStyle = 'rgba(255,255,255,0.4)';
        ctx.font = '500 26px -apple-system, system-ui, sans-serif';
        const numWidth = ctx.measureText(formatNumber(remaining)).width;
        ctx.font = '800 64px -apple-system, system-ui, sans-serif';
        const actualNumWidth = ctx.measureText(formatNumber(remaining)).width;
        ctx.font = '500 26px -apple-system, system-ui, sans-serif';
        ctx.fillText(goal.unit + ' zostáva', cardX + 36 + actualNumWidth + 14, y + 165);

        // Progress bar
        const barY = y + cardH - 30;
        const barW = cardW - 72;
        ctx.fillStyle = 'rgba(255,255,255,0.06)';
        roundRect(ctx, cardX + 36, barY, barW, 8, 4);
        ctx.fill();

        ctx.fillStyle = color;
        roundRect(ctx, cardX + 36, barY, barW * (percent / 100), 8, 4);
        ctx.fill();

        // Percent on right
        ctx.fillStyle = 'rgba(255,255,255,0.5)';
        ctx.font = '700 26px -apple-system, system-ui, sans-serif';
        ctx.textAlign = 'right';
        ctx.fillText(percent + '%', cardX + cardW - 36, y + 45);
        ctx.textAlign = 'left';

        y += cardH + 20;
    });

    // Download
    const link = document.createElement('a');
    link.download = 'moje-ciele-wallpaper.png';
    link.href = canvas.toDataURL('image/png');
    link.click();
}

function roundRect(ctx, x, y, w, h, r) {
    if (typeof r === 'number') r = { tl: r, tr: r, br: r, bl: r };
    ctx.beginPath();
    ctx.moveTo(x + r.tl, y);
    ctx.lineTo(x + w - r.tr, y);
    ctx.quadraticCurveTo(x + w, y, x + w, y + r.tr);
    ctx.lineTo(x + w, y + h - r.br);
    ctx.quadraticCurveTo(x + w, y + h, x + w - r.br, y + h);
    ctx.lineTo(x + r.bl, y + h);
    ctx.quadraticCurveTo(x, y + h, x, y + h - r.bl);
    ctx.lineTo(x, y + r.tl);
    ctx.quadraticCurveTo(x, y, x + r.tl, y);
    ctx.closePath();
}

// === Settings ===
function renderSettings() {
    document.getElementById('deadline-input').value = state.deadline;
}

document.getElementById('deadline-input').addEventListener('change', (e) => {
    state.deadline = e.target.value;
    saveState();
});

document.getElementById('export-btn').addEventListener('click', () => {
    const data = JSON.stringify(state, null, 2);
    const blob = new Blob([data], { type: 'application/json' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = 'moje-ciele-backup.json';
    a.click();
    URL.revokeObjectURL(url);
});

document.getElementById('reset-btn').addEventListener('click', () => {
    if (confirm('Naozaj chceš resetovať všetky dáta? Tento krok sa nedá vrátiť.')) {
        localStorage.removeItem(STORAGE_KEY);
        state = {
            goals: JSON.parse(JSON.stringify(DEFAULT_GOALS)),
            deadline: getDefaultDeadline(),
            startDate: new Date().toISOString().split('T')[0]
        };
        saveState();
        renderGoals();
        showScreen('main');
    }
});

// === Service Worker Registration ===
if ('serviceWorker' in navigator) {
    navigator.serviceWorker.register('sw.js').catch(() => {});
}

// === Init ===
renderGoals();
