document.addEventListener('DOMContentLoaded', () => {
    const searchInput = document.getElementById('skill-search');
    const dropdown = document.getElementById('autocomplete-dropdown');
    const chipsContainer = document.getElementById('chips-container');
    const noSkillsMsg = document.getElementById('no-skills-msg');
    const submitBtn = document.getElementById('submit-skills-btn');

    let allSkills = [];
    let selectedSkills = new Map(); // Map of skillId -> { name, level }

    // Fetch all available skills from DB
    fetch('/api/skills')
        .then(res => res.json())
        .then(data => {
            allSkills = data;
            // Fetch any existing skills for this session to prepopulate
            loadExistingSessionSkills();
        })
        .catch(err => console.error('Failed to load skills:', err));

    function loadExistingSessionSkills() {
        fetch('/api/user-skills')
            .then(res => res.json())
            .then(data => {
                if (data && data.length > 0) {
                    data.forEach(us => {
                        addSkillToSelected(us.skillId, us.name, us.level);
                    });
                }
            })
            .catch(err => console.error('Failed to load existing user skills:', err));
    }

    // Filter and show dropdown on input
    searchInput.addEventListener('input', () => {
        const query = searchInput.value.toLowerCase().trim();
        if (!query) {
            dropdown.style.display = 'none';
            return;
        }

        const filtered = allSkills.filter(skill => 
            skill.name.toLowerCase().includes(query) && !selectedSkills.has(skill.id)
        );

        renderDropdown(filtered);
    });

    // Close dropdown on outside click
    document.addEventListener('click', (e) => {
        if (!searchInput.contains(e.target) && !dropdown.contains(e.target)) {
            dropdown.style.display = 'none';
        }
    });

    function renderDropdown(skills) {
        dropdown.innerHTML = '';
        if (skills.length === 0) {
            dropdown.style.display = 'none';
            return;
        }

        skills.forEach(skill => {
            const item = document.createElement('div');
            item.className = 'autocomplete-item';
            item.textContent = skill.name;
            item.addEventListener('click', () => {
                addSkillToSelected(skill.id, skill.name, 'BEGINNER');
                searchInput.value = '';
                dropdown.style.display = 'none';
                searchInput.focus();
            });
            dropdown.appendChild(item);
        });

        dropdown.style.display = 'block';
    }

    function addSkillToSelected(id, name, level) {
        if (selectedSkills.has(id)) return;

        selectedSkills.set(id, { name, level });
        
        // Remove "No skills" message
        if (noSkillsMsg) noSkillsMsg.style.display = 'none';

        // Create chip
        const chip = document.createElement('div');
        chip.className = 'chip';
        chip.id = `chip-${id}`;
        
        chip.innerHTML = `
            <span class="chip-name">${name}</span>
            <select class="chip-select" data-id="${id}">
                <option value="BEGINNER" ${level === 'BEGINNER' ? 'selected' : ''}>Beginner</option>
                <option value="INTERMEDIATE" ${level === 'INTERMEDIATE' ? 'selected' : ''}>Intermediate</option>
                <option value="ADVANCED" ${level === 'ADVANCED' ? 'selected' : ''}>Advanced</option>
            </select>
            <button class="chip-remove" data-id="${id}">&times;</button>
        `;

        // Level change handler
        chip.querySelector('.chip-select').addEventListener('change', (e) => {
            const skillInfo = selectedSkills.get(id);
            if (skillInfo) {
                skillInfo.level = e.target.value;
            }
        });

        // Remove handler
        chip.querySelector('.chip-remove').addEventListener('click', () => {
            selectedSkills.delete(id);
            chip.remove();
            updateSubmitButtonState();
            if (selectedSkills.size === 0 && noSkillsMsg) {
                noSkillsMsg.style.display = 'inline';
            }
        });

        chipsContainer.appendChild(chip);
        updateSubmitButtonState();
    }

    function updateSubmitButtonState() {
        if (selectedSkills.size > 0) {
            submitBtn.classList.remove('btn-disabled');
            submitBtn.disabled = false;
        } else {
            submitBtn.classList.add('btn-disabled');
            submitBtn.disabled = true;
        }
    }

    submitBtn.addEventListener('click', () => {
        const payload = Array.from(selectedSkills.entries()).map(([id, info]) => ({
            skillId: id,
            level: info.level
        }));

        submitBtn.textContent = 'Saving...';
        submitBtn.disabled = true;

        fetch('/api/user-skills', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(payload)
        })
        .then(res => {
            if (res.ok) {
                window.location.href = 'roles.html';
            } else {
                alert('Something went wrong. Please try again.');
                submitBtn.textContent = 'Next: Select Target Roles \u2192';
                submitBtn.disabled = false;
            }
        })
        .catch(err => {
            console.error('Submit failed:', err);
            submitBtn.textContent = 'Next: Select Target Roles \u2192';
            submitBtn.disabled = false;
        });
    });

    // --- Stage 11: Resume Upload Logic ---
    const uploadZone = document.getElementById('upload-zone');
    const fileInput = document.getElementById('resume-file-input');
    const loadingOverlay = document.getElementById('upload-loading-overlay');

    if (uploadZone && fileInput) {
        // Trigger file input click
        uploadZone.addEventListener('click', (e) => {
            // Prevent recursive trigger when clicking overlay or details
            if (e.target.closest('#upload-loading-overlay')) return;
            fileInput.click();
        });

        // Handle file select
        fileInput.addEventListener('change', () => {
            if (fileInput.files.length > 0) {
                handleFileSelection(fileInput.files[0]);
            }
        });

        // Drag & Drop event handlers
        ['dragenter', 'dragover'].forEach(eventName => {
            uploadZone.addEventListener(eventName, (e) => {
                e.preventDefault();
                e.stopPropagation();
                uploadZone.classList.add('dragover');
            }, false);
        });

        ['dragleave', 'drop'].forEach(eventName => {
            uploadZone.addEventListener(eventName, (e) => {
                e.preventDefault();
                e.stopPropagation();
                uploadZone.classList.remove('dragover');
            }, false);
        });

        uploadZone.addEventListener('drop', (e) => {
            const dt = e.dataTransfer;
            const files = dt.files;
            if (files.length > 0) {
                handleFileSelection(files[0]);
            }
        }, false);
    }

    function handleFileSelection(file) {
        const allowedExtensions = /(\.pdf|\.txt)$/i;
        if (!allowedExtensions.exec(file.name)) {
            alert('Invalid file format. Please upload a PDF or TXT file.');
            fileInput.value = ''; // clear input
            return;
        }
        uploadResume(file);
    }

    function uploadResume(file) {
        if (!loadingOverlay) return;
        
        loadingOverlay.classList.add('active');

        const formData = new FormData();
        formData.append('file', file);

        fetch('/api/resume/upload', {
            method: 'POST',
            body: formData
        })
        .then(res => {
            loadingOverlay.classList.remove('active');
            fileInput.value = '';
            if (!res.ok) {
                return res.text().then(text => { throw new Error(text); });
            }
            return res.json();
        })
        .then(detectedSkills => {
            if (!detectedSkills || detectedSkills.length === 0) {
                alert('We could not detect any matching skills from your resume. Try adding them manually!');
                return;
            }

            // Clear all previously selected skills and chips
            selectedSkills.clear();
            const chipsContainer = document.getElementById('chips-container');
            if (chipsContainer) {
                chipsContainer.innerHTML = '<span id="no-skills-msg" style="color: var(--text-secondary); font-size: 0.9rem; margin-left: 0.5rem; display: none;">No skills added yet.</span>';
            }

            // Add newly detected skills
            let count = 0;
            detectedSkills.forEach(ds => {
                if (!selectedSkills.has(ds.skillId)) {
                    addSkillToSelected(ds.skillId, ds.name, ds.level);
                    count++;
                }
            });

            if (count > 0) {
                alert(`Successfully matched and added ${count} new skills from your resume! Please verify and adjust your levels.`);
            }
        })
        .catch(err => {
            loadingOverlay.classList.remove('active');
            fileInput.value = '';
            console.error('Resume upload failed:', err);
            alert('Failed to parse resume: ' + err.message);
        });
    }
});
