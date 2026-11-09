document.addEventListener('DOMContentLoaded', function () {
    // Quick Credentials Fill on Login
    const credBadges = document.querySelectorAll('.cred-badge');
    if (credBadges.length > 0) {
        credBadges.forEach(badge => {
            badge.addEventListener('click', function () {
                const email = this.getAttribute('data-email');
                const emailInput = document.getElementById('emailInput');
                const passwordInput = document.getElementById('passwordInput');
                if (emailInput && passwordInput) {
                    emailInput.value = email;
                    passwordInput.value = 'password123';
                }
            });
        });
    }

    // Chart.js initialization for Principal Dashboard if present
    const statusChartCanvas = document.getElementById('statusChart');
    const typeChartCanvas = document.getElementById('typeChart');

    if (statusChartCanvas && typeof Chart !== 'undefined') {
        fetch('/analytics/api/data')
            .then(res => res.json())
            .then(data => {
                // Status Chart (Doughnut)
                if (data.statusBreakdown) {
                    const labels = Object.keys(data.statusBreakdown);
                    const values = Object.values(data.statusBreakdown);
                    new Chart(statusChartCanvas, {
                        type: 'doughnut',
                        data: {
                            labels: labels,
                            datasets: [{
                                data: values,
                                backgroundColor: ['#4f46e5', '#10b981', '#f59e0b', '#ef4444', '#06b6d4', '#8b5cf6']
                            }]
                        },
                        options: {
                            responsive: true,
                            plugins: {
                                legend: { position: 'bottom' }
                            }
                        }
                    });
                }

                // Type Breakdown Chart (Bar)
                if (typeChartCanvas && data.typeBreakdown) {
                    const typeLabels = Object.keys(data.typeBreakdown);
                    const typeValues = Object.values(data.typeBreakdown);
                    new Chart(typeChartCanvas, {
                        type: 'bar',
                        data: {
                            labels: typeLabels,
                            datasets: [{
                                label: 'Number of Requests',
                                data: typeValues,
                                backgroundColor: '#6366f1',
                                borderRadius: 8
                            }]
                        },
                        options: {
                            responsive: true,
                            scales: {
                                y: { beginAtZero: true, ticks: { stepSize: 1 } }
                            }
                        }
                    });
                }
            })
            .catch(err => console.error("Error fetching analytics data:", err));
    }
});
