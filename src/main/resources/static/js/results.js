document.addEventListener('DOMContentLoaded', () => {
    const urlParams = new URLSearchParams(window.location.search);
    const rolesParam = urlParams.get('roles');

    if (!rolesParam) {
        document.getElementById('ranked-roles-list').innerHTML = `
            <div style="color: var(--danger); text-align: center;">No target roles selected. <a href="roles.html" style="color: var(--primary-hover);">Go back and select roles.</a></div>
        `;
        return;
    }

    // Set Back to Roles button link
    const backToRolesBtn = document.getElementById('back-to-roles-btn');
    if (backToRolesBtn) {
        backToRolesBtn.href = `roles.html?roles=${rolesParam}`;
    }

    // Fetch analysis results from API
    fetch(`/api/analysis?roles=${rolesParam}`)
        .then(res => {
            if (!res.ok) throw new Error('Failed to load analysis');
            return res.json();
        })
        .then(data => {
            renderResults(data);
        })
        .catch(err => {
            console.error('Analysis failed:', err);
            document.getElementById('ranked-roles-list').innerHTML = `
                <div style="color: var(--danger); text-align: center;">Failed to compute analysis. Please try again.</div>
            `;
        });

    function renderResults(data) {
        const { overallReadiness, roleAnalyses } = data;

        // 1. Render Overall Readiness Progress Bar
        const readinessVal = document.getElementById('readiness-percentage');
        const readinessBar = document.getElementById('readiness-progress-bar');
        readinessVal.textContent = `${overallReadiness}%`;
        setTimeout(() => {
            readinessBar.style.width = `${overallReadiness}%`;
        }, 100);

        // Sort role analyses by match percentage descending
        const sortedRoles = [...roleAnalyses].sort((a, b) => b.matchPercentage - a.matchPercentage);

        // 2. Render Ranked Roles List
        const rolesListContainer = document.getElementById('ranked-roles-list');
        rolesListContainer.innerHTML = '';

        sortedRoles.forEach((roleAnalysis, index) => {
            let medal = '🎖️';
            if (index === 0) medal = '🥇';
            else if (index === 1) medal = '🥈';
            else if (index === 2) medal = '🥉';

            const card = document.createElement('a');
            card.className = 'role-rank-card';
            card.href = `role-detail.html?role=${roleAnalysis.roleId}&allRoles=${rolesParam}`;
            
            card.innerHTML = `
                <div class="role-medal">${medal}</div>
                <div class="role-rank-info">
                    <div class="role-rank-header">
                        <span class="role-rank-title">${roleAnalysis.roleName}</span>
                        <span class="role-rank-percentage">${roleAnalysis.matchPercentage}%</span>
                    </div>
                    <div class="progress-track" style="height: 8px;">
                        <div class="progress-bar" style="width: 0%; height: 100%;"></div>
                    </div>
                </div>
            `;

            rolesListContainer.appendChild(card);

            // Animate card progress bar
            setTimeout(() => {
                const bar = card.querySelector('.progress-bar');
                if (bar) bar.style.width = `${roleAnalysis.matchPercentage}%`;
            }, 150 + index * 100);
        });

        // 3. Render Recommendation Callout (Stage 6)
        if (sortedRoles.length > 0) {
            const topRole = sortedRoles[0];
            const recContainer = document.getElementById('recommendation-container');
            const recBody = document.getElementById('rec-body');

            // Find strong skills names
            const strongSkillNames = topRole.strongSkills.map(s => s.name);
            const strongText = strongSkillNames.length > 0 
                ? `<strong>${strongSkillNames.join(', ')}</strong>` 
                : 'none yet';

            // Find top 3 missing/weak skills sorted by importance weight
            const gaps = [...topRole.weakSkills, ...topRole.missingSkills]
                .sort((a, b) => b.importanceWeight - a.importanceWeight);
            
            const topGaps = gaps.slice(0, 3);
            const gapListItems = topGaps.map(g => {
                const typeLabel = topRole.weakSkills.some(w => w.skillId === g.skillId) ? 'Needs Improvement' : 'Missing';
                const color = typeLabel === 'Missing' ? 'var(--danger)' : 'var(--warning)';
                return `<li><strong>${g.name}</strong> (Priority weight: ${g.importanceWeight}/5) - <span style="color: ${color}; font-size: 0.85rem; font-weight: 600;">${typeLabel}</span></li>`;
            });

            let gapText = '';
            if (gapListItems.length > 0) {
                gapText = `
                    <p style="margin-top: 0.5rem;">To bridge the gap, you should focus on developing these top skills:</p>
                    <ul>${gapListItems.join('')}</ul>
                `;
            } else {
                gapText = `<p style="margin-top: 0.5rem; color: var(--success); font-weight: 600;">Excellent! You already meet all key requirements for this role.</p>`;
            }

            recBody.innerHTML = `
                <p>Based on your profile, your best career match is <strong>${topRole.roleName}</strong> with a match score of <strong>${topRole.matchPercentage}%</strong>.</p>
                <p>You have demonstrated strong foundational capability in: ${strongText}.</p>
                ${gapText}
            `;
            recContainer.style.display = 'block';
        }

        // 6. Render User Skills Profile (Stage 12)
        if (data.userSkills) {
            renderUserSkills(data.userSkills);
        }

        // 4. Render Priority Gaps (Stage 8)
        if (data.prioritySkills) {
            renderPriorityGaps(data.prioritySkills);
            renderRoadmap(data.prioritySkills);
        }

        // 5. Render Final Polish Summary Panel (Stage 10)
        renderSummaryPanel(roleAnalyses, rolesParam);
    }

    function renderUserSkills(userSkills) {
        const container = document.getElementById('user-skills-list');
        if (!container) return;

        if (userSkills.length === 0) {
            container.innerHTML = `<div style="color: var(--text-secondary); font-size: 0.9rem;">No skills registered.</div>`;
            return;
        }

        container.innerHTML = userSkills.map(us => {
            const levelClass = us.level.toLowerCase();
            const levelLabel = us.level.charAt(0) + us.level.slice(1).toLowerCase();
            return `
                <div class="profile-skill-badge">
                    <span>${us.name}</span>
                    <span class="profile-skill-level ${levelClass}">${levelLabel}</span>
                </div>
            `;
        }).join('');
    }

    function renderPriorityGaps(prioritySkills) {
        const container = document.getElementById('stage8-priority-ranking');
        if (!container) return;

        if (prioritySkills.length === 0) {
            container.innerHTML = `
                <h2 style="font-size: 1.4rem; margin-top: 2rem; margin-bottom: 1rem; font-weight: 600;">Priority Skill Gaps</h2>
                <div style="background: rgba(255,255,255,0.02); border: 1px solid var(--card-border); border-radius: 20px; padding: 1.5rem; text-align: center; color: var(--success); font-weight: 600;">
                    🎉 Congratulations! You have no skill gaps for the selected target roles.
                </div>
            `;
            return;
        }

        const p1 = prioritySkills.filter(s => s.bucket === 'Priority 1');
        const p2 = prioritySkills.filter(s => s.bucket === 'Priority 2');
        const p3 = prioritySkills.filter(s => s.bucket === 'Priority 3');

        const mapListToCards = (list) => {
            if (list.length === 0) return '<div style="color: var(--text-secondary); text-align: center; font-size: 0.9rem; padding: 1rem;">No gaps</div>';
            return list.map(s => {
                const statusClass = s.status.toLowerCase();
                const scoreLabel = `Score: ${s.priorityScore}`;
                return `
                    <div class="priority-item-card">
                        <div class="priority-item-name">${s.name}</div>
                        <div class="priority-item-meta">
                            <span class="priority-status-badge ${statusClass}">${s.status}</span>
                            <span class="priority-score-badge">${scoreLabel}</span>
                        </div>
                    </div>
                `;
            }).join('');
        };

        container.innerHTML = `
            <h2 style="font-size: 1.4rem; margin-top: 2rem; margin-bottom: 0.5rem; font-weight: 600;">Priority Skill Gaps</h2>
            <p style="color: var(--text-secondary); margin-bottom: 1.5rem; font-size: 0.95rem;">
                Consolidated gaps across all selected roles, prioritized by frequency, role importance weight, and your current level.
            </p>
            <div class="priority-board">
                <div class="priority-column p1">
                    <div class="priority-column-header">
                        <span class="priority-column-title">Priority 1 (High)</span>
                        <span class="priority-column-count">${p1.length}</span>
                    </div>
                    <div class="priority-list">${mapListToCards(p1)}</div>
                </div>
                <div class="priority-column p2">
                    <div class="priority-column-header">
                        <span class="priority-column-title">Priority 2 (Medium)</span>
                        <span class="priority-column-count">${p2.length}</span>
                    </div>
                    <div class="priority-list">${mapListToCards(p2)}</div>
                </div>
                <div class="priority-column p3">
                    <div class="priority-column-header">
                        <span class="priority-column-title">Priority 3 (Low)</span>
                        <span class="priority-column-count">${p3.length}</span>
                    </div>
                    <div class="priority-list">${mapListToCards(p3)}</div>
                </div>
            </div>
        `;
    }

    function renderRoadmap(prioritySkills) {
        const container = document.getElementById('stage9-learning-roadmap');
        if (!container) return;

        if (prioritySkills.length === 0) return; // Handled by priority gaps screen

        const DEPENDENCIES = {
            'React': ['JavaScript'],
            'TypeScript': ['JavaScript'],
            'Responsive Design': ['CSS', 'HTML'],
            'REST APIs': ['JavaScript', 'Python', 'Java'],
            'Authentication': ['Database', 'SQL', 'Node.js', 'Spring Boot', 'Django/Flask'],
            'Node.js': ['JavaScript'],
            'Spring Boot': ['Java', 'OOP', 'SQL', 'Database'],
            'Django/Flask': ['Python', 'OOP', 'SQL', 'Database'],
            'Collections': ['Java'],
            'Exception Handling': ['Java'],
            'OOP': ['Java', 'Python'],
            'Data Structures': ['Java', 'Python'],
            'Pandas/NumPy': ['Python'],
            'Statistics': ['Python'],
            'Data Visualization': ['Pandas/NumPy', 'Excel', 'Python'],
            'Data Cleaning': ['Pandas/NumPy', 'SQL', 'Excel'],
            'Machine Learning': ['Python', 'Statistics', 'Pandas/NumPy'],
            'Deep Learning': ['Machine Learning'],
            'Model Deployment': ['Machine Learning', 'Docker', 'Cloud (AWS/Azure/GCP)'],
            'Docker': ['Linux', 'Git'],
            'Kubernetes': ['Docker'],
            'CI/CD': ['Git', 'Docker'],
            'Cloud (AWS/Azure/GCP)': ['Linux'],
            'Scripting': ['Linux', 'Python']
        };

        // Topological Sort keeping Priority Weights in consideration
        const visited = new Set();
        const temp = new Set();
        const sortedRoadmap = [];

        const skillMap = new Map(prioritySkills.map(s => [s.name, s]));
        const sortedByPriority = [...prioritySkills].sort((a, b) => b.priorityScore - a.priorityScore);

        function visit(nodeName) {
            if (temp.has(nodeName)) return; // Cycle guard
            if (visited.has(nodeName)) return;

            temp.add(nodeName);

            const prereqs = DEPENDENCIES[nodeName] || [];
            for (const prereq of prereqs) {
                if (skillMap.has(prereq)) {
                    visit(prereq);
                }
            }

            temp.delete(nodeName);
            visited.add(nodeName);
            sortedRoadmap.push(skillMap.get(nodeName));
        }

        for (const skill of sortedByPriority) {
            if (!visited.has(skill.name)) {
                visit(skill.name);
            }
        }

        // Render Steps
        let stepsHtml = '';
        sortedRoadmap.forEach((skill, index) => {
            const stepNum = index + 1;
            let badgeClass = 'p3';
            if (skill.bucket === 'Priority 1') badgeClass = 'p1';
            else if (skill.bucket === 'Priority 2') badgeClass = 'p2';

            const arrow = index < sortedRoadmap.length - 1 ? '<div class="roadmap-arrow">&darr;</div>' : '';

            stepsHtml += `
                <div class="roadmap-step">
                    <div class="roadmap-card">
                        <div>
                            <div class="roadmap-step-num">Step ${stepNum}</div>
                            <div class="roadmap-step-name">${skill.name}</div>
                        </div>
                        <span class="roadmap-step-badge ${badgeClass}">${skill.bucket}</span>
                    </div>
                    ${arrow}
                </div>
            `;
        });

        container.innerHTML = `
            <h2 style="font-size: 1.4rem; margin-top: 2rem; margin-bottom: 0.5rem; font-weight: 600;">Personalized Learning Roadmap</h2>
            <p style="color: var(--text-secondary); margin-bottom: 1.5rem; font-size: 0.95rem;">
                A step-by-step roadmap to acquire missing skills, sorted with core prerequisites first.
            </p>
            <div class="roadmap-container">
                ${stepsHtml}
            </div>
        `;
    }

    function renderSummaryPanel(roleAnalyses, rolesParam) {
        const container = document.getElementById('stage10-summary-panel');
        if (!container) return;

        if (roleAnalyses.length === 0) return;

        // Sort role analyses by match percentage descending to find best match
        const sortedRoles = [...roleAnalyses].sort((a, b) => b.matchPercentage - a.matchPercentage);
        const bestMatch = sortedRoles[0];
        const alternativeMatches = sortedRoles.slice(1);

        // Strong skills bullets
        const strongBullets = bestMatch.strongSkills.length > 0
            ? bestMatch.strongSkills.map(s => `<li>${s.name} (${s.userLevel})</li>`).join('')
            : '<li>No strong skills registered for this role yet.</li>';

        // Focus-next bullets (top 3 missing/weak skills by importance_weight)
        const gaps = [...bestMatch.weakSkills, ...bestMatch.missingSkills]
            .sort((a, b) => b.importanceWeight - a.importanceWeight);
        const topGaps = gaps.slice(0, 3);
        const focusBullets = topGaps.length > 0
            ? topGaps.map(g => `<li><strong>${g.name}</strong> (Importance: ${g.importanceWeight}/5)</li>`).join('')
            : '<li>🎉 No focus skills needed! You have met all requirements.</li>';

        // Alternative table rows
        let alternativeRows = '';
        if (alternativeMatches.length === 0) {
            alternativeRows = `<tr><td colspan="2" style="text-align: center; color: var(--text-secondary);">No alternative target roles selected.</td></tr>`;
        } else {
            alternativeRows = alternativeMatches.map(alt => `
                <tr onclick="window.location.href='role-detail.html?role=${alt.roleId}&allRoles=${rolesParam}'">
                    <td>${alt.roleName}</td>
                    <td style="font-weight: 700; color: var(--primary-hover); text-align: right;">${alt.matchPercentage}%</td>
                </tr>
            `).join('');
        }

        container.innerHTML = `
            <div class="summary-panel">
                <div class="summary-title">Summary Dashboard</div>
                <div class="summary-grid">
                    <div class="summary-left">
                        <div>
                            <div class="summary-subheading">🏆 Best Match: ${bestMatch.roleName} (${bestMatch.matchPercentage}%)</div>
                            <p style="font-size: 0.95rem; margin-bottom: 0.75rem; color: var(--text-secondary);">
                                Why you fit (Your existing strengths):
                            </p>
                            <ul class="summary-list">${strongBullets}</ul>
                        </div>
                        <div>
                            <div class="summary-subheading">🎯 Focus Next Gaps</div>
                            <p style="font-size: 0.95rem; margin-bottom: 0.75rem; color: var(--text-secondary);">
                                Prioritize developing these top missing/weak skills for your best match:
                            </p>
                            <ul class="summary-list">${focusBullets}</ul>
                        </div>
                    </div>
                    <div class="summary-right">
                        <div class="summary-subheading">📊 Alternative Career Fits</div>
                        <table class="alternative-table">
                            <thead>
                                <tr>
                                    <th>Role</th>
                                    <th style="text-align: right;">Match %</th>
                                </tr>
                            </thead>
                            <tbody>
                                ${alternativeRows}
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>
        `;
    }
});


