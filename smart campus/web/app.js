const API_BASE = 'http://localhost:8081/api';
let currentUser = null;
let sessionId = null;

// Login
async function login() {
    const username = document.getElementById('username').value;
    const password = document.getElementById('password').value;
    
    try {
        const response = await fetch(`${API_BASE}/login`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ username, password })
        });
        
        const data = await response.json();
        
        if (data.success) {
            sessionId = data.sessionId;
            currentUser = data.user;
            document.getElementById('loginPage').classList.add('hidden');
            document.getElementById('mainPage').classList.remove('hidden');
            document.getElementById('currentUser').textContent = currentUser.username;
            
            if (currentUser.role === 'ADMIN') {
                document.getElementById('adminMenu').classList.remove('hidden');
            }
            
            showDashboard();
        } else {
            document.getElementById('loginError').textContent = 'Invalid credentials';
        }
    } catch (error) {
        document.getElementById('loginError').textContent = 'Connection error';
    }
}

// Logout
async function logout() {
    await fetch(`${API_BASE}/logout`, {
        method: 'POST',
        credentials: 'include'
    });
    
    currentUser = null;
    sessionId = null;
    document.getElementById('loginPage').classList.remove('hidden');
    document.getElementById('mainPage').classList.add('hidden');
}

// Navigation
function showDashboard() {
    hideAllSections();
    document.getElementById('dashboard').classList.remove('hidden');
    loadDashboard();
}

function showAssets() {
    hideAllSections();
    document.getElementById('assets').classList.remove('hidden');
    loadAllAssets();
}

function showMaintenance() {
    hideAllSections();
    document.getElementById('maintenance').classList.remove('hidden');
    loadMaintenance();
}

function showWarranty() {
    hideAllSections();
    document.getElementById('warranty').classList.remove('hidden');
    loadWarranty();
}

function showReports() {
    hideAllSections();
    document.getElementById('reports').classList.remove('hidden');
}

function showUsers() {
    hideAllSections();
    document.getElementById('users').classList.remove('hidden');
    loadUsers();
}

function showDepartments() {
    hideAllSections();
    document.getElementById('departments').classList.remove('hidden');
    loadDepartments();
}

function showAuditLog() {
    hideAllSections();
    document.getElementById('auditLog').classList.remove('hidden');
    loadAuditLog();
}

function hideAllSections() {
    document.querySelectorAll('.section').forEach(s => s.classList.add('hidden'));
}

// Dashboard
async function loadDashboard() {
    try {
        const response = await fetch(`${API_BASE}/assets`, {
            credentials: 'include'
        });
        const assets = await response.json();
        
        const total = assets.length;
        const totalValue = assets.reduce((sum, a) => sum + a.cost, 0);
        const available = assets.filter(a => a.status === 'AVAILABLE').length;
        const maintenance = assets.filter(a => a.status === 'UNDER_MAINTENANCE').length;
        
        document.getElementById('totalAssets').textContent = total;
        document.getElementById('totalValue').textContent = `$${totalValue.toFixed(2)}`;
        document.getElementById('availableAssets').textContent = available;
        document.getElementById('maintenanceAssets').textContent = maintenance;
    } catch (error) {
        console.error('Error loading dashboard:', error);
    }
}

// Assets
async function loadAllAssets() {
    try {
        const response = await fetch(`${API_BASE}/assets`, {
            credentials: 'include'
        });
        const assets = await response.json();
        displayAssets(assets);
    } catch (error) {
        console.error('Error loading assets:', error);
    }
}

function displayAssets(assets) {
    const table = document.getElementById('assetsTable');
    if (assets.length === 0) {
        table.innerHTML = '<p>No assets found.</p>';
        return;
    }
    
    let html = '<table><thead><tr><th>ID</th><th>Name</th><th>Category</th><th>Location</th><th>Status</th><th>Cost</th><th>Actions</th></tr></thead><tbody>';
    
    assets.forEach(asset => {
        html += `<tr>
            <td>${asset.assetId}</td>
            <td>${asset.name}</td>
            <td>${asset.category}</td>
            <td>${asset.location}</td>
            <td>${asset.status}</td>
            <td>$${asset.cost.toFixed(2)}</td>
            <td>
                ${currentUser.role === 'ADMIN' ? `<button onclick="deleteAsset('${asset.assetId}')">Delete</button>` : ''}
            </td>
        </tr>`;
    });
    
    html += '</tbody></table>';
    table.innerHTML = html;
}

async function searchAssets() {
    const query = document.getElementById('searchInput').value;
    if (!query) {
        loadAllAssets();
        return;
    }
    
    try {
        const response = await fetch(`${API_BASE}/assets/search?name=${encodeURIComponent(query)}`, {
            credentials: 'include'
        });
        const assets = await response.json();
        displayAssets(assets);
    } catch (error) {
        console.error('Error searching assets:', error);
    }
}

function showAddAssetForm() {
    document.getElementById('addAssetModal').classList.remove('hidden');
}

function closeModal(modalId) {
    document.getElementById(modalId).classList.add('hidden');
}

document.getElementById('addAssetForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    
    const asset = {
        assetId: document.getElementById('assetId').value,
        name: document.getElementById('assetName').value,
        category: document.getElementById('assetCategory').value,
        purchaseDate: document.getElementById('assetPurchaseDate').value,
        warrantyPeriodMonths: parseInt(document.getElementById('assetWarranty').value),
        location: document.getElementById('assetLocation').value,
        cost: parseFloat(document.getElementById('assetCost').value),
        status: 'AVAILABLE'
    };
    
    try {
        const response = await fetch(`${API_BASE}/assets`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            credentials: 'include',
            body: JSON.stringify(asset)
        });
        
        if (response.ok) {
            closeModal('addAssetModal');
            loadAllAssets();
            document.getElementById('addAssetForm').reset();
        }
    } catch (error) {
        console.error('Error adding asset:', error);
    }
});

async function deleteAsset(assetId) {
    if (!confirm('Are you sure you want to delete this asset?')) return;
    
    try {
        const response = await fetch(`${API_BASE}/assets?assetId=${assetId}`, {
            method: 'DELETE',
            credentials: 'include'
        });
        
        if (response.ok) {
            loadAllAssets();
        }
    } catch (error) {
        console.error('Error deleting asset:', error);
    }
}

// Maintenance
async function loadMaintenance() {
    try {
        const response = await fetch(`${API_BASE}/maintenance`, {
            credentials: 'include'
        });
        const requests = await response.json();
        displayMaintenance(requests);
    } catch (error) {
        console.error('Error loading maintenance:', error);
    }
}

function displayMaintenance(requests) {
    const table = document.getElementById('maintenanceTable');
    if (requests.length === 0) {
        table.innerHTML = '<p>No maintenance requests found.</p>';
        return;
    }
    
    let html = '<table><thead><tr><th>Request ID</th><th>Asset</th><th>Description</th><th>Status</th><th>Requested Date</th></tr></thead><tbody>';
    
    requests.forEach(req => {
        html += `<tr>
            <td>${req.requestId}</td>
            <td>${req.asset.name}</td>
            <td>${req.description}</td>
            <td>${req.status}</td>
            <td>${req.requestedDate}</td>
        </tr>`;
    });
    
    html += '</tbody></table>';
    table.innerHTML = html;
}

function showCreateMaintenanceForm() {
    loadAssetsForMaintenance();
    document.getElementById('maintenanceModal').classList.remove('hidden');
}

async function loadAssetsForMaintenance() {
    try {
        const response = await fetch(`${API_BASE}/assets`, {
            credentials: 'include'
        });
        const assets = await response.json();
        const select = document.getElementById('maintenanceAssetId');
        select.innerHTML = '<option value="">Select Asset</option>';
        assets.forEach(asset => {
            select.innerHTML += `<option value="${asset.assetId}">${asset.name} (${asset.assetId})</option>`;
        });
    } catch (error) {
        console.error('Error loading assets:', error);
    }
}

document.getElementById('maintenanceForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    
    const request = {
        assetId: document.getElementById('maintenanceAssetId').value,
        description: document.getElementById('maintenanceDescription').value
    };
    
    try {
        const response = await fetch(`${API_BASE}/maintenance`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            credentials: 'include',
            body: JSON.stringify(request)
        });
        
        if (response.ok) {
            closeModal('maintenanceModal');
            loadMaintenance();
            document.getElementById('maintenanceForm').reset();
        }
    } catch (error) {
        console.error('Error creating maintenance request:', error);
    }
});

// Warranty
async function loadWarranty() {
    try {
        const response = await fetch(`${API_BASE}/warranty`, {
            credentials: 'include'
        });
        const data = await response.json();
        displayWarranty(data);
    } catch (error) {
        console.error('Error loading warranty:', error);
    }
}

function displayWarranty(data) {
    const container = document.getElementById('warrantyAlerts');
    let html = '<h3>Expiring Soon (within 30 days)</h3>';
    
    if (data.expiring.length === 0) {
        html += '<p>No assets with expiring warranty.</p>';
    } else {
        data.expiring.forEach(asset => {
            html += `<div class="warranty-alert expiring">
                <strong>${asset.name}</strong> (${asset.assetId}) - Expires in ${Math.ceil((new Date(asset.warrantyExpirationDate) - new Date()) / (1000 * 60 * 60 * 24))} days
                <br>Location: ${asset.location}
            </div>`;
        });
    }
    
    html += '<h3 style="margin-top: 2rem;">Expired</h3>';
    if (data.expired.length === 0) {
        html += '<p>No assets with expired warranty.</p>';
    } else {
        data.expired.forEach(asset => {
            html += `<div class="warranty-alert expired">
                <strong>${asset.name}</strong> (${asset.assetId}) - Warranty expired
                <br>Location: ${asset.location}
            </div>`;
        });
    }
    
    container.innerHTML = html;
}

// Reports
async function generateReport(type) {
    try {
        const response = await fetch(`${API_BASE}/reports?type=${type}`, {
            credentials: 'include'
        });
        const data = await response.json();
        displayReport(data.data, type);
    } catch (error) {
        console.error('Error generating report:', error);
    }
}

function displayReport(data, type) {
    const container = document.getElementById('reportContent');
    let html = '';
    
    data.forEach(item => {
        html += `<div class="report-section">
            <h3>${item.key}: ${item.count} assets (Total Value: $${item.totalValue.toFixed(2)})</h3>
        </div>`;
    });
    
    container.innerHTML = html;
}

// Users
async function loadUsers() {
    try {
        const response = await fetch(`${API_BASE}/users`, {
            credentials: 'include'
        });
        const users = await response.json();
        displayUsers(users);
    } catch (error) {
        console.error('Error loading users:', error);
    }
}

function displayUsers(users) {
    const table = document.getElementById('usersTable');
    let html = '<table><thead><tr><th>User ID</th><th>Username</th><th>Email</th><th>Role</th></tr></thead><tbody>';
    
    users.forEach(user => {
        html += `<tr>
            <td>${user.userId}</td>
            <td>${user.username}</td>
            <td>${user.email}</td>
            <td>${user.role}</td>
        </tr>`;
    });
    
    html += '</tbody></table>';
    table.innerHTML = html;
}

// Departments
async function loadDepartments() {
    try {
        const response = await fetch(`${API_BASE}/departments`, {
            credentials: 'include'
        });
        const departments = await response.json();
        displayDepartments(departments);
    } catch (error) {
        console.error('Error loading departments:', error);
    }
}

function displayDepartments(departments) {
    const table = document.getElementById('departmentsTable');
    let html = '<table><thead><tr><th>Department ID</th><th>Name</th><th>Location</th><th>Contact Person</th></tr></thead><tbody>';
    
    departments.forEach(dept => {
        html += `<tr>
            <td>${dept.departmentId}</td>
            <td>${dept.name}</td>
            <td>${dept.location}</td>
            <td>${dept.contactPerson}</td>
        </tr>`;
    });
    
    html += '</tbody></table>';
    table.innerHTML = html;
}

// Audit Log
async function loadAuditLog() {
    try {
        const response = await fetch(`${API_BASE}/audit`, {
            credentials: 'include'
        });
        const logs = await response.json();
        displayAuditLog(logs);
    } catch (error) {
        console.error('Error loading audit log:', error);
    }
}

function displayAuditLog(logs) {
    const table = document.getElementById('auditLogTable');
    let html = '<table><thead><tr><th>Timestamp</th><th>User</th><th>Action</th><th>Entity</th><th>ID</th><th>Details</th></tr></thead><tbody>';
    
    logs.forEach(log => {
        html += `<tr>
            <td>${log.timestamp}</td>
            <td>${log.userId}</td>
            <td>${log.action}</td>
            <td>${log.entityType}</td>
            <td>${log.entityId}</td>
            <td>${log.details}</td>
        </tr>`;
    });
    
    html += '</tbody></table>';
    table.innerHTML = html;
}

