document.addEventListener('DOMContentLoaded', () => {
    const urlParams = new URLSearchParams(window.location.search);
    const targetRoleId = parseInt(urlParams.get('role'), 10);
    const allRoles = urlParams.get('allRoles');

    if (!targetRoleId || !allRoles) {
        window.location.href = 'roles.html';
        return;
    }

    // Set Back to Results button URL
    const backBtn = document.getElementById('back-to-results-btn');
    backBtn.href = `results.html?roles=${allRoles}`;

    // Fetch analysis for all roles to find details for the target role
    fetch(`/api/analysis?roles=${allRoles}`)
        .then(res => {
            if (!res.ok) throw new Error('Failed to load analysis');
            return res.json();
        })
        .then(data => {
            const roleData = data.roleAnalyses.find(r => r.roleId === targetRoleId);
            if (!roleData) {
                alert('Role analysis data not found.');
                window.location.href = `results.html?roles=${allRoles}`;
                return;
            }
            renderRoleDetails(roleData);
        })
        .catch(err => {
            console.error('Failed to load role details:', err);
        });

    function renderRoleDetails(role) {
        document.getElementById('role-name-heading').textContent = role.roleName;
        document.getElementById('role-match-badge').textContent = `${role.matchPercentage}% Match`;
        document.getElementById('role-subtitle').textContent = `Fit Analysis for ${role.roleName}`;

        // 1. Render Strengths (not expandable)
        const strengthsContainer = document.getElementById('strengths-list');
        strengthsContainer.innerHTML = '';
        if (role.strongSkills.length === 0) {
            strengthsContainer.innerHTML = '<div style="color: var(--text-secondary); font-size: 0.95rem;">None recorded at Intermediate+ level.</div>';
        } else {
            role.strongSkills.forEach(s => {
                const card = document.createElement('div');
                card.className = 'skill-detail-card';
                card.innerHTML = `
                    <div class="skill-header">
                        <div class="skill-title-group">
                            <span class="skill-label-name">${s.name}</span>
                            <span class="weight-badge">Importance: ${s.importanceWeight}/5</span>
                        </div>
                        <span style="color: var(--success); font-size: 0.85rem; font-weight: 600;">STRONG (${s.userLevel})</span>
                    </div>
                `;
                strengthsContainer.appendChild(card);
            });
        }

        // 2. Render Needs Improvement (expandable)
        const improvementsContainer = document.getElementById('improvements-list');
        improvementsContainer.innerHTML = '';
        if (role.weakSkills.length === 0) {
            improvementsContainer.innerHTML = '<div style="color: var(--text-secondary); font-size: 0.95rem;">None. Your matched skills are all solid!</div>';
        } else {
            role.weakSkills.forEach(s => {
                const card = createExpandableSkillCard(s, 'WEAK');
                improvementsContainer.appendChild(card);
            });
        }

        // 3. Render Missing Skills (expandable)
        const missingContainer = document.getElementById('missing-list');
        missingContainer.innerHTML = '';
        if (role.missingSkills.length === 0) {
            missingContainer.innerHTML = '<div style="color: var(--text-secondary); font-size: 0.95rem;">None. You possess all required skills for this role!</div>';
        } else {
            role.missingSkills.forEach(s => {
                const card = createExpandableSkillCard(s, 'MISSING');
                missingContainer.appendChild(card);
            });
        }
    }

    function createExpandableSkillCard(skill, type) {
        const card = document.createElement('div');
        card.className = 'skill-detail-card expandable';
        card.dataset.id = skill.skillId;
        card.dataset.loaded = 'false';

        const labelColor = type === 'WEAK' ? 'var(--warning)' : 'var(--danger)';
        const labelText = type === 'WEAK' ? 'WEAK (Beginner)' : 'MISSING';

        card.innerHTML = `
            <div class="skill-header">
                <div class="skill-title-group">
                    <span class="skill-label-name">${skill.name}</span>
                    <span class="weight-badge">Importance: ${skill.importanceWeight}/5</span>
                </div>
                <div style="display: flex; align-items: center; gap: 0.75rem;">
                    <span style="color: ${labelColor}; font-size: 0.85rem; font-weight: 600;">${labelText}</span>
                    <span class="expand-chevron">&#9662;</span>
                </div>
            </div>
            <div class="skill-expandable-content">
                <div class="expandable-inner">
                    <div style="text-align: center; color: var(--text-secondary);">Loading roadmap details...</div>
                </div>
            </div>
        `;

        card.addEventListener('click', (e) => {
            // Avoid triggering when clicking links or text inside expanded content
            if (e.target.closest('.skill-expandable-content')) return;

            const isExpanded = card.classList.contains('expanded');
            
            // Collapse all other expanded cards first for clean accordion UI
            document.querySelectorAll('.skill-detail-card.expanded').forEach(otherCard => {
                if (otherCard !== card) otherCard.classList.remove('expanded');
            });

            if (isExpanded) {
                card.classList.remove('expanded');
            } else {
                card.classList.add('expanded');
                if (card.dataset.loaded === 'false') {
                    fetchSkillDetails(skill.skillId, card);
                }
            }
        });

        return card;
    }

    function fetchSkillDetails(skillId, cardElement) {
        const innerContainer = cardElement.querySelector('.expandable-inner');
        
        fetch(`/api/skills/${skillId}/details`)
            .then(res => {
                if (!res.ok) throw new Error('Details not found');
                return res.json();
            })
            .then(details => {
                renderSkillDetails(details, innerContainer);
                cardElement.dataset.loaded = 'true';
            })
            .catch(err => {
                console.error(err);
                innerContainer.innerHTML = '<div style="color: var(--danger);">Failed to load details.</div>';
            });
    }

    function renderSkillDetails(details, container) {
        // Format numbered topics
        let topicsHtml = '';
        if (details.whatToLearn) {
            const lines = details.whatToLearn.split('\n').filter(line => line.trim().length > 0);
            const listItems = lines.map(line => {
                // Remove numbers if already numbered
                const cleanLine = line.replace(/^\d+[\.\s\-]+/, '');
                return `<li>${cleanLine}</li>`;
            });
            topicsHtml = `<ol>${listItems.join('')}</ol>`;
        }

        container.innerHTML = `
            <div>
                <div class="info-block-title">Why it matters</div>
                <div class="info-block-content">${details.whyItMatters || 'No explanation available.'}</div>
            </div>
            <div>
                <div class="info-block-title">What to learn</div>
                <div class="info-block-content">${topicsHtml || 'No subtopics listed.'}</div>
            </div>
            <div>
                <div class="info-block-title">Practice Project</div>
                <div class="info-block-content" style="border-left: 2px dashed rgba(139, 92, 246, 0.4); padding-left: 0.75rem; font-style: italic;">
                    ${details.practiceProject || 'No project suggestions available.'}
                </div>
            </div>
        `;
    }
});
