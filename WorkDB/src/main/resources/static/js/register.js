document.addEventListener('DOMContentLoaded', function() {
    initializeRegisterPage();
});

function initializeRegisterPage() {
    showMessagesFromURL();

    setupPhoneMask();

    setupFormValidation();

    setupFormSubmit();
}

function showMessagesFromURL() {
    const urlParams = new URLSearchParams(window.location.search);
    const errorAlert = document.getElementById('errorAlert');
    const successAlert = document.getElementById('successAlert');

    if (urlParams.has('error') && errorAlert) {
        showAlert('errorAlert', 'Ошибка при регистрации. Попробуйте еще раз.');
    }

    if (urlParams.has('success') && successAlert) {
        showAlert('successAlert', 'Регистрация прошла успешно! Теперь вы можете войти.');
    }
}

function showAlert(alertId, message) {
    const alertElement = document.getElementById(alertId);
    if (alertElement) {
        alertElement.textContent = message;
        alertElement.style.display = 'block';

        setTimeout(() => {
            alertElement.style.opacity = '1';
            let opacity = 1;
            const fadeOut = setInterval(() => {
                if (opacity <= 0) {
                    clearInterval(fadeOut);
                    alertElement.style.display = 'none';
                    alertElement.style.opacity = '1';
                } else {
                    opacity -= 0.05;
                    alertElement.style.opacity = opacity;
                }
            }, 50);
        }, 5000);
    }
}

window.togglePassword = function(fieldId) {
    const field = document.getElementById(fieldId);
    const toggle = field.nextElementSibling;

    if (!field || !toggle) return;

    if (field.type === 'password') {
        field.type = 'text';
        toggle.textContent = '🔒';
        toggle.setAttribute('aria-label', 'Скрыть пароль');
    } else {
        field.type = 'password';
        toggle.textContent = '👁️';
        toggle.setAttribute('aria-label', 'Показать пароль');
    }

    field.focus();
}

function setupPhoneMask() {
    const phoneInput = document.getElementById('phone');
    if (!phoneInput) return;

    phoneInput.addEventListener('input', function(e) {
        let x = e.target.value.replace(/\D/g, '').match(/(\d{0,1})(\d{0,3})(\d{0,3})(\d{0,2})(\d{0,2})/);
        e.target.value = !x[2] ? x[1] : '+' + x[1] + ' (' + x[2] + ') ' + x[3] + (x[4] ? '-' + x[4] : '') + (x[5] ? '-' + x[5] : '');
    });

    phoneInput.addEventListener('blur', function() {
        validateField('phone');
    });
}

function setupFormValidation() {
    const form = document.getElementById('registerForm');
    if (!form) return;

    const fields = ['username', 'email', 'phone', 'password', 'confirmPassword'];
    fields.forEach(fieldId => {
        const field = document.getElementById(fieldId);
        if (field) {
            field.addEventListener('input', function() {
                validateField(fieldId);
            });

            field.addEventListener('blur', function() {
                validateField(fieldId);
            });
        }
    });

    const confirmPassword = document.getElementById('confirmPassword');
    const password = document.getElementById('password');
    if (confirmPassword && password) {
        password.addEventListener('input', function() {
            validateField('confirmPassword');
        });
    }
}

function validateField(fieldId) {
    const field = document.getElementById(fieldId);
    if (!field) return true;

    let isValid = true;
    let errorMessage = '';

    switch(fieldId) {
        case 'username':
            if (field.value.length < 3) {
                errorMessage = 'Имя пользователя должно быть не менее 3 символов';
                isValid = false;
            } else if (field.value.length > 20) {
                errorMessage = 'Имя пользователя должно быть не более 20 символов';
                isValid = false;
            }
            break;

        case 'email':
            const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
            if (!emailRegex.test(field.value)) {
                errorMessage = 'Введите корректный email';
                isValid = false;
            }
            break;

        case 'phone':
            const phoneRegex = /^\+7\s\(\d{3}\)\s\d{3}-\d{2}-\d{2}$/;
            if (!phoneRegex.test(field.value)) {
                errorMessage = 'Введите корректный номер телефона';
                isValid = false;
            }
            break;

        case 'password':
            if (field.value.length < 6) {
                errorMessage = 'Пароль должен быть не менее 6 символов';
                isValid = false;
            }
            break;

        case 'confirmPassword':
            const password = document.getElementById('password').value;
            if (field.value !== password) {
                errorMessage = 'Пароли не совпадают';
                isValid = false;
            }
            break;
    }

    if (!isValid) {
        showFieldError(field, errorMessage);
    } else {
        clearFieldError(field);
    }

    return isValid;
}

function showFieldError(field, message) {
    field.classList.add('is-invalid');
    const errorElement = document.getElementById(field.id + 'Error');
    if (errorElement) {
        errorElement.textContent = message;
        errorElement.style.display = 'block';
    }
}

function clearFieldError(field) {
    field.classList.remove('is-invalid');
    const errorElement = document.getElementById(field.id + 'Error');
    if (errorElement) {
        errorElement.style.display = 'none';
    }
}

function validateForm() {
    let isValid = true;
    const fields = ['username', 'email', 'phone', 'password', 'confirmPassword'];

    fields.forEach(fieldId => {
        isValid = validateField(fieldId) && isValid;
    });

    return isValid;
}

function setupFormSubmit() {
    const form = document.getElementById('registerForm');
    const registerBtn = document.getElementById('registerBtn');
    const btnText = document.getElementById('registerBtnText');
    const spinner = document.getElementById('registerSpinner');

    if (!form || !registerBtn) return;

    form.addEventListener('submit', function(e) {
        if (!validateForm()) {
            e.preventDefault();
            const firstError = form.querySelector('.is-invalid');
            if (firstError) {
                firstError.focus();
            }
            return;
        }

        if (btnText && spinner) {
            btnText.style.display = 'none';
            spinner.style.display = 'inline-block';
            registerBtn.disabled = true;
        }

        setTimeout(() => {
            if (btnText && spinner) {
                btnText.style.display = 'inline-block';
                spinner.style.display = 'none';
                registerBtn.disabled = false;
            }
        }, 10000);
    });
}

document.addEventListener('DOMContentLoaded', function() {

    const confirmPasswordField = document.getElementById('confirmPassword');
    if (confirmPasswordField && !confirmPasswordField.nextElementSibling.classList.contains('password-toggle')) {
        const toggleBtn = document.createElement('button');
        toggleBtn.type = 'button';
        toggleBtn.className = 'password-toggle';
        toggleBtn.textContent = '👁️';
        toggleBtn.onclick = function() { togglePassword('confirmPassword'); };
        confirmPasswordField.parentNode.appendChild(toggleBtn);
    }
});