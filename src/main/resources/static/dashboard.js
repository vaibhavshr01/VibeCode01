// Dashboard JavaScript - Inventory Management System
// API Base URL
const API_BASE_URL = '/api/reports';

// Global chart instances
let categoryChart = null;
let warehouseChart = null;

// Initialize dashboard on page load
document.addEventListener('DOMContentLoaded', async function() {
    console.log('Dashboard initializing...');

    // Load all API data (including summary cards)
    await loadAllData();

    // Refresh data every 30 seconds
    setInterval(loadAllData, 30000);
});

/**
 * Manual refresh triggered by button click
 */
function manualRefresh() {
    console.log('Manual refresh triggered');

    const refreshBtn = document.getElementById('refreshBtn');
    const timestamp = document.getElementById('lastUpdated');

    // Add refreshing state
    refreshBtn.classList.add('refreshing');
    timestamp.classList.add('updating');

    // Load all data
    loadAllData().finally(() => {
        // Remove refreshing state after a short delay
        setTimeout(() => {
            refreshBtn.classList.remove('refreshing');
            timestamp.classList.remove('updating');
        }, 500);
    });
}

/**
 * Update the last updated timestamp
 */
function updateTimestamp() {
    const now = new Date();
    const timeString = now.toLocaleTimeString('en-US', {
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit'
    });

    const timestampElement = document.getElementById('lastUpdated');
    if (timestampElement) {
        timestampElement.innerHTML = `<i class="bi bi-clock"></i> Updated: ${timeString}`;
    }
}

/**
 * Update summary cards with real data from APIs
 */
async function updateSummaryCards() {
    console.log('Updating summary cards with live API data...');

    try {
        // Fetch all required data in parallel
        const [categoryValue, topProducts, lowStockAlerts, warehouseUtilization] = await Promise.all([
            fetch(`${API_BASE_URL}/inventory-value-by-category`).then(r => r.json()),
            fetch(`${API_BASE_URL}/top-products?limit=100`).then(r => r.json()),
            fetch(`${API_BASE_URL}/low-stock-alerts`).then(r => r.json()),
            fetch(`${API_BASE_URL}/warehouse-utilization`).then(r => r.json())
        ]);

        // Calculate total inventory value from all categories
        const totalValue = categoryValue.reduce((sum, cat) => sum + parseFloat(cat.totalValue), 0);
        document.getElementById('totalValue').textContent =
            '$' + totalValue.toLocaleString('en-US', {
                minimumFractionDigits: 2,
                maximumFractionDigits: 2
            });

        // Set low stock alert count
        document.getElementById('lowStockCount').textContent = lowStockAlerts.length;

        // Set total product count
        document.getElementById('totalProducts').textContent = topProducts.length;

        // Calculate average warehouse utilization
        const avgUtilization = warehouseUtilization.length > 0
            ? warehouseUtilization.reduce((sum, w) => sum + w.utilizationPercentage, 0) / warehouseUtilization.length
            : 0;

        document.getElementById('totalWarehouses').textContent = avgUtilization.toFixed(1) + '%';

        // Update the label for warehouse card
        const warehouseLabel = document.querySelector('#totalWarehouses').nextElementSibling;
        if (warehouseLabel) {
            warehouseLabel.textContent = 'Avg Warehouse Utilization';
        }

        console.log('Summary cards updated with live data:', {
            totalValue: totalValue,
            lowStockCount: lowStockAlerts.length,
            productCount: topProducts.length,
            avgUtilization: avgUtilization.toFixed(1) + '%'
        });
    } catch (error) {
        console.error('Error updating summary cards:', error);
        // Show error state in cards if needed
    }
}

/**
 * Load all dashboard data
 */
async function loadAllData() {
    console.log('Loading all dashboard data...');

    await Promise.all([
        updateSummaryCards(),
        loadCategoryValue(),
        loadTopProducts(),
        loadWarehouseUtilization(),
        loadLowStockAlerts()
    ]);

    // Update timestamp after all data is loaded
    updateTimestamp();

    console.log('All data loaded successfully');
}

/**
 * Load and display Inventory Value by Category
 */
async function loadCategoryValue() {
    const contentId = 'categoryValueContent';
    showLoading(contentId);

    try {
        console.log('Fetching category value data...');
        const response = await fetch(`${API_BASE_URL}/inventory-value-by-category`);

        if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status}`);
        }

        const data = await response.json();
        console.log('Category value data received:', data.length, 'categories');
        displayCategoryValue(data);
    } catch (error) {
        console.error('Error loading category value:', error);
        showError(contentId, 'Failed to load inventory value by category data');
    }
}

/**
 * Load and display Top Products
 */
async function loadTopProducts() {
    const contentId = 'topProductsContent';
    showLoading(contentId);

    try {
        console.log('Fetching top products data...');
        const response = await fetch(`${API_BASE_URL}/top-products?limit=5`);

        if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status}`);
        }

        const data = await response.json();
        console.log('Top products data received:', data.length, 'products');
        displayTopProducts(data);
    } catch (error) {
        console.error('Error loading top products:', error);
        showError(contentId, 'Failed to load top products data');
    }
}

/**
 * Load and display Warehouse Utilization
 */
async function loadWarehouseUtilization() {
    const contentId = 'warehouseUtilizationContent';
    showLoading(contentId);

    try {
        console.log('Fetching warehouse utilization data...');
        const response = await fetch(`${API_BASE_URL}/warehouse-utilization`);

        if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status}`);
        }

        const data = await response.json();
        console.log('Warehouse utilization data received:', data.length, 'warehouses');
        displayWarehouseUtilization(data);
    } catch (error) {
        console.error('Error loading warehouse utilization:', error);
        showError(contentId, 'Failed to load warehouse utilization data');
    }
}

/**
 * Load and display Low Stock Alerts
 */
async function loadLowStockAlerts() {
    const contentId = 'lowStockAlertsContent';
    showLoading(contentId);

    try {
        console.log('Fetching low stock alerts data...');
        const response = await fetch(`${API_BASE_URL}/low-stock-alerts`);

        if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status}`);
        }

        const data = await response.json();
        console.log('Low stock alerts data received:', data.length, 'alerts');
        displayLowStockAlerts(data);
    } catch (error) {
        console.error('Error loading low stock alerts:', error);
        showError(contentId, 'Failed to load low stock alerts data');
    }
}

/**
 * Display Category Value data as bar chart
 */
function displayCategoryValue(data) {
    const container = document.getElementById('categoryValueContent');

    if (!data || data.length === 0) {
        container.innerHTML = '<div class="alert alert-info"><i class="bi bi-info-circle"></i> No category data available</div>';
        return;
    }

    // Destroy existing chart if it exists
    if (categoryChart) {
        categoryChart.destroy();
    }

    // Create canvas element
    container.innerHTML = '<div class="chart-wrapper"><canvas id="categoryChart"></canvas></div>';
    const ctx = document.getElementById('categoryChart').getContext('2d');

    // Prepare chart data
    const labels = data.map(item => item.categoryName);
    const values = data.map(item => parseFloat(item.totalValue));

    // Color palette
    const colors = [
        'rgba(52, 152, 219, 0.8)',  // Blue
        'rgba(46, 204, 113, 0.8)',  // Green
        'rgba(155, 89, 182, 0.8)',  // Purple
        'rgba(241, 196, 15, 0.8)',  // Yellow
        'rgba(231, 76, 60, 0.8)',   // Red
        'rgba(26, 188, 156, 0.8)'   // Teal
    ];

    // Create chart
    categoryChart = new Chart(ctx, {
        type: 'bar',
        data: {
            labels: labels,
            datasets: [{
                label: 'Inventory Value ($)',
                data: values,
                backgroundColor: colors.slice(0, data.length),
                borderColor: colors.slice(0, data.length).map(color => color.replace('0.8', '1')),
                borderWidth: 2,
                borderRadius: 8,
                barThickness: 50
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: {
                    display: true,
                    position: 'top',
                    labels: {
                        font: {
                            size: 12,
                            family: "'Segoe UI', Tahoma, Geneva, Verdana, sans-serif"
                        }
                    }
                },
                tooltip: {
                    backgroundColor: 'rgba(44, 62, 80, 0.9)',
                    padding: 12,
                    titleFont: {
                        size: 14
                    },
                    bodyFont: {
                        size: 13
                    },
                    callbacks: {
                        label: function(context) {
                            const value = context.parsed.y;
                            return 'Value: $' + value.toLocaleString('en-US', {
                                minimumFractionDigits: 2,
                                maximumFractionDigits: 2
                            });
                        }
                    }
                }
            },
            scales: {
                y: {
                    beginAtZero: true,
                    ticks: {
                        callback: function(value) {
                            return '$' + value.toLocaleString();
                        },
                        font: {
                            size: 11
                        }
                    },
                    grid: {
                        color: 'rgba(0, 0, 0, 0.05)'
                    }
                },
                x: {
                    grid: {
                        display: false
                    },
                    ticks: {
                        font: {
                            size: 11
                        }
                    }
                }
            }
        }
    });

    console.log('Category value chart created successfully');
}

/**
 * Display Top Products data in table
 */
function displayTopProducts(data) {
    const container = document.getElementById('topProductsContent');

    if (!data || data.length === 0) {
        container.innerHTML = '<div class="alert alert-info"><i class="bi bi-info-circle"></i> No product data available</div>';
        return;
    }

    let html = '<div class="table-container"><table class="table custom-table table-sm">';
    html += '<thead><tr><th>Product</th><th>Category</th><th class="text-end">Total Qty</th><th class="text-center">Warehouses</th></tr></thead><tbody>';

    data.forEach(item => {
        html += `<tr>
            <td>
                <strong>${escapeHtml(item.productName)}</strong><br>
                <small class="text-muted">${escapeHtml(item.productSku)}</small>
            </td>
            <td><span class="badge bg-primary badge-custom">${escapeHtml(item.categoryName)}</span></td>
            <td class="text-end">${item.totalQuantity.toLocaleString()}</td>
            <td class="text-center"><span class="badge bg-secondary">${item.warehouseCount}</span></td>
        </tr>`;
    });

    html += '</tbody></table></div>';
    container.innerHTML = html;
}

/**
 * Display Warehouse Utilization as horizontal bar chart
 */
function displayWarehouseUtilization(data) {
    const container = document.getElementById('warehouseUtilizationContent');

    if (!data || data.length === 0) {
        container.innerHTML = '<div class="alert alert-info"><i class="bi bi-info-circle"></i> No warehouse data available</div>';
        return;
    }

    // Destroy existing chart if it exists
    if (warehouseChart) {
        warehouseChart.destroy();
    }

    // Create canvas element
    container.innerHTML = '<div class="chart-wrapper"><canvas id="warehouseChart"></canvas></div>';
    const ctx = document.getElementById('warehouseChart').getContext('2d');

    // Prepare chart data
    const labels = data.map(warehouse => warehouse.warehouseName);
    const percentages = data.map(warehouse => parseFloat(warehouse.utilizationPercentage).toFixed(1));

    // Determine colors based on utilization percentage
    const backgroundColors = percentages.map(percentage => {
        if (percentage > 80) return 'rgba(231, 76, 60, 0.8)';   // Red for high
        if (percentage > 50) return 'rgba(243, 156, 18, 0.8)';  // Orange for medium
        return 'rgba(46, 204, 113, 0.8)';                       // Green for low
    });

    const borderColors = backgroundColors.map(color => color.replace('0.8', '1'));

    // Create chart
    warehouseChart = new Chart(ctx, {
        type: 'bar',
        data: {
            labels: labels,
            datasets: [{
                label: 'Utilization %',
                data: percentages,
                backgroundColor: backgroundColors,
                borderColor: borderColors,
                borderWidth: 2,
                borderRadius: 8
            }]
        },
        options: {
            indexAxis: 'y',  // Horizontal bar chart
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: {
                    display: true,
                    position: 'top',
                    labels: {
                        font: {
                            size: 12,
                            family: "'Segoe UI', Tahoma, Geneva, Verdana, sans-serif"
                        }
                    }
                },
                tooltip: {
                    backgroundColor: 'rgba(44, 62, 80, 0.9)',
                    padding: 12,
                    titleFont: {
                        size: 14
                    },
                    bodyFont: {
                        size: 13
                    },
                    callbacks: {
                        label: function(context) {
                            const warehouseData = data[context.dataIndex];
                            return [
                                `Utilization: ${context.parsed.x}%`,
                                `Items: ${warehouseData.totalItemsStored.toLocaleString()} / ${warehouseData.warehouseCapacity.toLocaleString()}`,
                                `Products: ${warehouseData.uniqueProductCount}`,
                                `Value: $${parseFloat(warehouseData.totalInventoryValue).toLocaleString('en-US', {
                                    minimumFractionDigits: 2,
                                    maximumFractionDigits: 2
                                })}`
                            ];
                        }
                    }
                }
            },
            scales: {
                x: {
                    beginAtZero: true,
                    max: 100,
                    ticks: {
                        callback: function(value) {
                            return value + '%';
                        },
                        font: {
                            size: 11
                        }
                    },
                    grid: {
                        color: 'rgba(0, 0, 0, 0.05)'
                    }
                },
                y: {
                    grid: {
                        display: false
                    },
                    ticks: {
                        font: {
                            size: 11
                        }
                    }
                }
            }
        }
    });

    console.log('Warehouse utilization chart created successfully');
}

/**
 * Display Low Stock Alerts with color coding
 */
function displayLowStockAlerts(data) {
    const container = document.getElementById('lowStockAlertsContent');

    if (!data || data.length === 0) {
        container.innerHTML = `
            <div class="alert alert-success">
                <i class="bi bi-check-circle"></i> All stock levels are adequate! No alerts at this time.
            </div>`;
        return;
    }

    let html = '';
    const displayCount = Math.min(data.length, 5);

    for (let i = 0; i < displayCount; i++) {
        const alert = data[i];

        // Determine severity class based on quantity
        const isCritical = alert.currentQuantity === 0;
        const severityClass = isCritical ? 'critical' : 'warning';

        // Badge color and class
        const badgeClass = isCritical ? 'bg-danger badge-critical' : 'bg-warning';

        html += `
        <div class="alert-item ${severityClass}">
            <div class="alert-item-header">
                <div>
                    <div class="alert-product">
                        ${isCritical ? '<i class="bi bi-exclamation-circle-fill text-danger"></i> ' : ''}
                        ${escapeHtml(alert.productName)}
                        ${isCritical ? ' <span class="badge badge-critical bg-danger">OUT OF STOCK</span>' : ''}
                    </div>
                    <div class="alert-warehouse">
                        <i class="bi bi-building"></i> ${escapeHtml(alert.warehouseName)}
                    </div>
                </div>
                <div class="text-end">
                    <span class="badge ${badgeClass}">${alert.currentQuantity} / ${alert.reorderLevel}</span>
                </div>
            </div>
            <small class="text-muted">
                <i class="bi bi-box"></i> SKU: ${escapeHtml(alert.productSku)} &nbsp;|&nbsp;
                <i class="bi bi-cart-plus"></i> Recommend ordering: <strong>${alert.recommendedOrderQuantity}</strong> units
                ${isCritical ? '<span class="text-danger"> - URGENT</span>' : ''}
            </small>
        </div>`;
    }

    if (data.length > 5) {
        html += `
            <div class="text-center mt-3">
                <small class="text-muted">
                    <i class="bi bi-exclamation-triangle"></i>
                    + ${data.length - 5} more alert${data.length - 5 !== 1 ? 's' : ''}
                </small>
            </div>`;
    }

    container.innerHTML = html;
}

/**
 * Show loading spinner
 */
function showLoading(containerId) {
    const container = document.getElementById(containerId);
    if (container) {
        container.innerHTML = `
            <div class="spinner-container">
                <div class="spinner-border text-primary" role="status">
                    <span class="visually-hidden">Loading...</span>
                </div>
                <p class="mt-2 text-muted">Loading data...</p>
            </div>`;
    }
}

/**
 * Show error message
 */
function showError(containerId, message) {
    const container = document.getElementById(containerId);
    if (container) {
        container.innerHTML = `
            <div class="alert alert-danger" role="alert">
                <i class="bi bi-exclamation-triangle"></i>
                <strong>Error:</strong> ${escapeHtml(message)}
                <br><small>Please check your network connection and try again.</small>
            </div>`;
    }
}

/**
 * Escape HTML to prevent XSS attacks
 */
function escapeHtml(text) {
    if (text === null || text === undefined) return '';
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

// Expose manual refresh function globally for the refresh button
window.manualRefresh = manualRefresh;

console.log('Dashboard JavaScript loaded successfully');
