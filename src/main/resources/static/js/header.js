document.addEventListener('DOMContentLoaded', () => {
    // Dynamically insert header if container is present
    const headerContainer = document.getElementById('global-header');
    if (!headerContainer) return;

    // Check login status
    fetch('/api/auth/status')
        .then(res => res.json())
        .then(status => {
            renderHeader(status);
            headerContainer.style.display = 'flex'; // show header
        })
        .catch(err => {
            console.error('Failed to check authentication status:', err);
            // Default fallback to Guest
            renderHeader({ authenticated: false, username: null });
            headerContainer.style.display = 'flex';
        });

    function renderHeader(status) {
        const userStatusContainer = document.getElementById('header-user-status');
        if (!userStatusContainer) return;

        if (status.authenticated) {
            userStatusContainer.innerHTML = `
                <span>👤 <span class="header-username">${status.username}</span></span>
                <span style="color: var(--card-border);">|</span>
                <a class="header-link" id="header-logout-btn">Logout</a>
            `;

            // Bind logout click
            const logoutBtn = document.getElementById('header-logout-btn');
            if (logoutBtn) {
                logoutBtn.addEventListener('click', () => {
                    fetch('/api/auth/logout', { method: 'POST' })
                        .then(res => {
                            if (res.ok) {
                                // Redirect or reload
                                window.location.reload();
                            } else {
                                alert('Logout failed.');
                            }
                        })
                        .catch(err => console.error('Logout error:', err));
                });
            }
        } else {
            userStatusContainer.innerHTML = `
                <span>👤 Guest</span>
                <span style="color: var(--card-border);">|</span>
                <a href="login.html" class="header-link">Sign In / Register</a>
            `;
        }
    }
});
