document.addEventListener('DOMContentLoaded', () => {
    const tabLogin = document.getElementById('tab-login');
    const tabSignup = document.getElementById('tab-signup');
    const usernameInput = document.getElementById('username');
    const passwordInput = document.getElementById('password');
    const submitBtn = document.getElementById('submit-auth-btn');
    const alertBox = document.getElementById('auth-alert');

    let mode = 'login'; // 'login' or 'signup'

    // Tab toggle logic
    tabLogin.addEventListener('click', () => {
        if (mode === 'login') return;
        mode = 'login';
        tabLogin.classList.add('active');
        tabSignup.classList.remove('active');
        submitBtn.textContent = 'Sign In';
        clearAlert();
    });

    tabSignup.addEventListener('click', () => {
        if (mode === 'signup') return;
        mode = 'signup';
        tabSignup.classList.add('active');
        tabLogin.classList.remove('active');
        submitBtn.textContent = 'Register';
        clearAlert();
    });

    // Form submission
    submitBtn.addEventListener('click', () => {
        const username = usernameInput.value.trim();
        const password = passwordInput.value.trim();

        if (!username || !password) {
            showAlert('Username and password are required.', 'error');
            return;
        }

        const endpoint = mode === 'login' ? '/api/auth/login' : '/api/auth/signup';
        submitBtn.disabled = true;
        submitBtn.textContent = mode === 'login' ? 'Signing In...' : 'Registering...';

        fetch(endpoint, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ username, password })
        })
        .then(async res => {
            const text = await res.text();
            if (!res.ok) throw new Error(text);
            return text;
        })
        .then(msg => {
            submitBtn.disabled = false;
            submitBtn.textContent = mode === 'login' ? 'Sign In' : 'Register';
            
            if (mode === 'signup') {
                showAlert('Account registered! Switching to Sign In...', 'success');
                setTimeout(() => {
                    mode = 'login';
                    tabLogin.classList.add('active');
                    tabSignup.classList.remove('active');
                    submitBtn.textContent = 'Sign In';
                    passwordInput.value = '';
                    clearAlert();
                }, 1500);
            } else {
                // Logged in!
                window.location.href = 'skills.html';
            }
        })
        .catch(err => {
            submitBtn.disabled = false;
            submitBtn.textContent = mode === 'login' ? 'Sign In' : 'Register';
            showAlert(err.message || 'Authentication failed. Please try again.', 'error');
        });
    });

    function showAlert(msg, type) {
        alertBox.textContent = msg;
        alertBox.className = `auth-alert ${type}`;
        alertBox.style.display = 'block';
    }

    function clearAlert() {
        alertBox.textContent = '';
        alertBox.style.display = 'none';
        alertBox.className = 'auth-alert';
    }
});
