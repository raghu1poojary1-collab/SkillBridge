document.addEventListener('DOMContentLoaded', () => {
    const rolesGrid = document.getElementById('roles-grid');
    const analyzeBtn = document.getElementById('analyze-btn');
    
    let selectedRoleIds = new Set();

    // Fetch all roles from database
    fetch('/api/roles')
        .then(res => res.json())
        .then(roles => {
            renderRoles(roles);
        })
        .catch(err => {
            console.error('Failed to load roles:', err);
            rolesGrid.innerHTML = `<div style="color: var(--danger); grid-column: 1/-1; text-align: center;">Failed to load roles. Please refresh.</div>`;
        });

    function renderRoles(roles) {
        rolesGrid.innerHTML = '';
        if (roles.length === 0) {
            rolesGrid.innerHTML = `<div style="color: var(--text-secondary); grid-column: 1/-1; text-align: center;">No roles found.</div>`;
            return;
        }

        roles.forEach(role => {
            const card = document.createElement('div');
            card.className = 'role-card';
            card.dataset.id = role.id;

            card.innerHTML = `
                <input type="checkbox" class="role-checkbox" id="role-chk-${role.id}" data-id="${role.id}">
                <span class="role-title">${role.name}</span>
            `;

            // Click card to toggle
            card.addEventListener('click', (e) => {
                // If the user clicked the checkbox itself, don't double trigger
                if (e.target.classList.contains('role-checkbox')) {
                    toggleRole(role.id, e.target.checked);
                    return;
                }
                const chk = card.querySelector('.role-checkbox');
                chk.checked = !chk.checked;
                toggleRole(role.id, chk.checked);
            });

            rolesGrid.appendChild(card);
        });
    }

    function toggleRole(roleId, isChecked) {
        const card = document.querySelector(`.role-card[data-id="${roleId}"]`);
        if (isChecked) {
            selectedRoleIds.add(roleId);
            if (card) card.classList.add('selected');
        } else {
            selectedRoleIds.delete(roleId);
            if (card) card.classList.remove('selected');
        }
        updateButtonState();
    }

    function updateButtonState() {
        if (selectedRoleIds.size > 0) {
            analyzeBtn.classList.remove('btn-disabled');
            analyzeBtn.disabled = false;
        } else {
            analyzeBtn.classList.add('btn-disabled');
            analyzeBtn.disabled = true;
        }
    }

    analyzeBtn.addEventListener('click', () => {
        if (selectedRoleIds.size === 0) return;
        const roleIdsParam = Array.from(selectedRoleIds).join(',');
        window.location.href = `results.html?roles=${roleIdsParam}`;
    });
});
