document.addEventListener('DOMContentLoaded', function() {
    initializeLoginPage();
});

function initializeLoginPage() {
    setupAutoHideAlerts();

    setupFormSubmit();

    setupKeyboardHandlers();

    setupFieldAnimations();

    const usernameField = document.getElementById('username');
    if (usernameField) {
        usernameField.focus();
    }
}

window.togglePassword = function() {
    const passwordField = document.getElementById('password');
    const toggleButton = document.querySelector('.password-toggle');

    if (!passwordField || !toggleButton) return;

    if (passwordField.type === 'password') {
        passwordField.type = 'text';
        toggleButton.textContent = '🔒';
        toggleButton.setAttribute('aria-label', 'Скрыть пароль');
    } else {
        passwordField.type = 'password';
        toggleButton.textContent = '👁️';
        toggleButton.setAttribute('aria-label', 'Показать пароль');
    }

    passwordField.focus();
}

function setupAutoHideAlerts() {
    const alerts = document.querySelectorAll('.alert');
    alerts.forEach(alert => {
        setTimeout(() => {
            fadeOutElement(alert);
        }, 5000);
    });
}

function fadeOutElement(element) {
    if (!element) return;

    element.style.transition = 'opacity 0.5s ease';
    element.style.opacity = '0';

    setTimeout(() => {
        if (element.parentNode) {
            element.style.display = 'none';
        }
    }, 500);
}

function setupFormSubmit() {
    const form = document.getElementById('loginForm');
    const loginBtn = document.getElementById('loginBtn');
    const btnText = document.getElementById('loginBtnText');
    const spinner = document.getElementById('loginSpinner');

    if (!form || !loginBtn) return;

    form.addEventListener('submit', function(e) {
        const username = document.getElementById('username')?.value.trim();
        const password = document.getElementById('password')?.value.trim();

        if (!username || !password) {
            e.preventDefault();

            let errorMessage = 'Пожалуйста, заполните все обязательные поля';
            const existingAlert = document.querySelector('.alert.alert-danger');

            if (existingAlert) {
                existingAlert.textContent = errorMessage;
            } else {
                const alert = document.createElement('div');
                alert.className = 'alert alert-danger';
                alert.innerHTML = `<strong>Ошибка!</strong> ${errorMessage}`;
                alert.style.animation = 'slideDown 0.5s ease';

                const header = document.querySelector('.auth-header');
                if (header) {
                    header.parentNode.insertBefore(alert, header.nextSibling);
                }

                setTimeout(() => fadeOutElement(alert), 5000);
            }

            if (!username) {
                document.getElementById('username')?.focus();
            } else if (!password) {
                document.getElementById('password')?.focus();
            }

            return;
        }

        if (btnText && spinner) {
            btnText.style.display = 'none';
            spinner.style.display = 'inline-block';
            loginBtn.disabled = true;
        }

        setTimeout(() => {
            if (btnText && spinner) {
                btnText.style.display = 'inline-block';
                spinner.style.display = 'none';
                loginBtn.disabled = false;
            }
        }, 10000);
    });
}

function setupKeyboardHandlers() {
    document.addEventListener('keypress', function(e) {
        if (e.key === 'Enter' && document.activeElement.tagName !== 'TEXTAREA') {
            const loginBtn = document.getElementById('loginBtn');
            if (loginBtn && !loginBtn.disabled) {
                loginBtn.click();
            }
        }
    });
}

function setupFieldAnimations() {
    const formControls = document.querySelectorAll('.form-control');
    formControls.forEach(control => {
        control.addEventListener('focus', function() {
            this.parentElement.style.transform = 'translateY(-2px)';
            this.parentElement.style.transition = 'transform 0.2s ease';
        });

        control.addEventListener('blur', function() {
            this.parentElement.style.transform = 'translateY(0)';
        });
    });
}