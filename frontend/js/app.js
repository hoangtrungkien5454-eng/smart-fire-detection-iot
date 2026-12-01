let authToken = localStorage.getItem('jwt_token') || '';
let currentRole = localStorage.getItem('user_role') || '';
let chartInstance = null;
let pollTimer = null;

async function login() {
  const username = document.getElementById('usernameInput').value;
  const password = document.getElementById('passwordInput').value;
  try {
    const res = await fetch('/api/auth/login', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username, password })
    });
    if (!res.ok) throw new Error('Sai tài khoản hoặc mật khẩu');
    const data = await res.json();
    authToken = data.token;
    currentRole = data.role;
    localStorage.setItem('jwt_token', authToken);
    localStorage.setItem('user_role', currentRole);
    initDashboard(data.username, data.role);
  } catch (err) {
    document.getElementById('loginError').innerText = err.message;
  }
}

function logout() {
  localStorage.clear();
  clearInterval(pollTimer);
  location.reload();
}

function initDashboard(username, role) {
  document.getElementById('loginSection').classList.add('hidden');
  document.getElementById('dashboardSection').classList.remove('hidden');
  document.getElementById('logoutBtn').classList.remove('hidden');
  document.getElementById('currentUserBadge').innerText = `${username} (${role})`;

  if (role === 'VIEWER') {
    document.getElementById('controlPanel').style.opacity = '0.6';
  }

  const ctx = document.getElementById('telemetryChart').getContext('2d');
  chartInstance = new Chart(ctx, {
    type: 'line',
    data: {
      labels: [],
      datasets: [
        { label: 'Nhiệt độ (°C)', data: [], borderColor: '#dc2626', tension: 0.2 },
        { label: 'Khói MQ-2', data: [], borderColor: '#475569', tension: 0.2 },
        { label: 'Khí Gas MQ-5', data: [], borderColor: '#d97706', tension: 0.2 }
      ]
    }
  });

  refreshAll();
  pollTimer = setInterval(refreshAll, 3000);
}

async function apiFetch(url, options = {}) {
  options.headers = {
    ...(options.headers || {}),
    'Authorization': `Bearer ${authToken}`,
    'Content-Type': 'application/json'
  };
  return fetch(url, options);
}

async function refreshAll() {
  try {
    const [devRes, telRes, alertRes] = await Promise.all([
      apiFetch('/api/devices'),
      apiFetch('/api/devices/fire-node-env-01/telemetry'),
      apiFetch('/api/alerts')
    ]);

    if (devRes.ok) {
      const devices = await devRes.json();
      const ctrl = devices.find(d => d.deviceId === 'fire-node-ctrl-01');
      document.getElementById('nodeStatusVal').innerText = ctrl ? ctrl.status : 'UNKNOWN';

      const tbody = document.getElementById('deviceTableBody');
      tbody.innerHTML = devices.map(d => `
        <tr>
          <td>${d.deviceId}</td>
          <td>${d.name}</td>
          <td><b>${d.status}</b></td>
          <td>${currentRole === 'ADMIN' && d.status !== 'LOCKED'
            ? `<button class="btn btn-sm" onclick="lockDevice('${d.deviceId}')">Khóa</button>` : '-'}</td>
        </tr>
      `).join('');
    }

    if (telRes.ok) {
      const list = await telRes.json();
      if (list.length > 0) {
        const latest = list[0];
        document.getElementById('tempVal').innerText = `${latest.temperature.toFixed(1)} °C`;
        document.getElementById('smokeVal').innerText = latest.smokeLevel;
        document.getElementById('gasVal').innerText = latest.gasLevel;

        const ordered = [...list].reverse();
        chartInstance.data.labels = ordered.map(x => new Date(x.receivedAt).toLocaleTimeString());
        chartInstance.data.datasets[0].data = ordered.map(x => x.temperature);
        chartInstance.data.datasets[1].data = ordered.map(x => x.smokeLevel);
        chartInstance.data.datasets[2].data = ordered.map(x => x.gasLevel);
        chartInstance.update('none');
      }
    }

    if (alertRes.ok) {
      const alerts = await alertRes.json();
      const tbody = document.getElementById('alertTableBody');
      tbody.innerHTML = alerts.map(a => `
        <tr>
          <td>${a.type}</td>
          <td>${a.severity}</td>
          <td>${a.value}</td>
          <td>${a.status}</td>
          <td>${a.status === 'OPEN' && currentRole !== 'VIEWER'
            ? `<button class="btn btn-primary btn-sm" onclick="ackAlert(${a.alertId})">Xác nhận</button>` : '-'}</td>
        </tr>
      `).join('');
    }
  } catch (e) {
    console.error(e);
  }
}

async function sendCommand(target, action) {
  const box = document.getElementById('commandFeedback');
  box.innerText = `Đang gửi lệnh ${target} -> ${action}...`;
  const res = await apiFetch('/api/devices/fire-node-ctrl-01/commands', {
    method: 'POST',
    body: JSON.stringify({ target, action, idempotencyKey: `${target}-${action}-${Date.now()}` })
  });
  const data = await res.json();
  if (res.ok) {
    box.innerText = `Đã gửi lệnh ${data.commandId} (${target}: ${action}) - Trạng thái: ${data.status}`;
  } else {
    box.innerText = `Từ chối lệnh: ${data.error || 'Không đủ quyền truy cập (403)'}`;
  }
}

async function lockDevice(deviceId) {
  await apiFetch(`/api/devices/${deviceId}/lock`, { method: 'POST' });
  refreshAll();
}

async function ackAlert(alertId) {
  await apiFetch(`/api/alerts/${alertId}/acknowledge`, { method: 'PATCH' });
  refreshAll();
}
