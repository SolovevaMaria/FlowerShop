// Инициализация при загрузке страницы
document.addEventListener('DOMContentLoaded', function() {
    console.log('DOM loaded, initializing admin scripts...');

    const csrfToken = document.querySelector('input[name="_csrf"]')?.value || '';
    console.log('CSRF token found:', csrfToken ? 'Yes' : 'No');

    initTooltips();

    const currentPath = window.location.pathname;
    console.log('Current path:', currentPath);

    if (currentPath.includes('/admin/bouquets')) {
        console.log('Initializing bouquets page');
        initBouquetsPage();
    } else if (currentPath.includes('/admin/flowers')) {
        console.log('Initializing flowers page');
        initFlowersPage();
    } else if (currentPath.includes('/admin/feed')) {
        console.log('Initializing feeds page');
        initFeedsPage();
    } else if (currentPath.includes('/admin/papers')) {
        console.log('Initializing papers page');
        initPapersPage();
    } else if (currentPath.includes('/admin/users')) {
        console.log('Initializing users page');
        initUsersPage();
    } else if (currentPath.includes('/admin/orders')) {
        console.log('Initializing orders page');
        initOrdersPage();
    }

    initCommonFunctions();
});

function initTooltips() {
    var tooltipTriggerList = [].slice.call(document.querySelectorAll('[data-bs-toggle="tooltip"]'));
    var tooltipList = tooltipTriggerList.map(function (tooltipTriggerEl) {
        return new bootstrap.Tooltip(tooltipTriggerEl);
    });
    console.log('Tooltips initialized:', tooltipList.length);
}

function initCommonFunctions() {
    setTimeout(function() {
        document.querySelectorAll('.alert').forEach(alert => {
            try {
                const bsAlert = new bootstrap.Alert(alert);
                bsAlert.close();
            } catch (e) {
                console.log('Could not close alert:', e);
            }
        });
    }, 5000);

    initSearch();

    initModalCleanup();
}

// Поиск по таблицам
function initSearch() {
    const searchInput = document.getElementById('searchBouquets') ||
        document.getElementById('searchFlowers') ||
        document.getElementById('searchFeeds') ||
        document.getElementById('searchPapers') ||
        document.getElementById('searchUsers') ||
        document.getElementById('searchOrders');

    if (searchInput) {
        console.log('Search input found:', searchInput.id);
        searchInput.addEventListener('input', function() {
            const query = this.value.toLowerCase();
            let rowsSelector = '';

            if (this.id === 'searchBouquets') rowsSelector = '.bouquet-row';
            else if (this.id === 'searchFlowers') rowsSelector = '.flower-row';
            else if (this.id === 'searchFeeds') rowsSelector = '.feed-row';
            else if (this.id === 'searchPapers') rowsSelector = '.paper-row';
            else if (this.id === 'searchUsers') rowsSelector = '.user-row';
            else if (this.id === 'searchOrders') rowsSelector = '.order-row';

            const rows = document.querySelectorAll(rowsSelector);
            console.log('Filtering rows:', rows.length);

            rows.forEach(row => {
                const searchData = row.getAttribute('data-search')?.toLowerCase() || '';
                if (searchData.includes(query)) {
                    row.style.display = '';
                } else {
                    row.style.display = 'none';
                }
            });
        });
    }

    // Фильтрация (заказы)
    const statusFilter = document.getElementById('statusFilter');
    if (statusFilter) {
        statusFilter.addEventListener('change', function() {
            const selectedStatus = this.value;
            const rows = document.querySelectorAll('.order-row');

            rows.forEach(row => {
                const rowStatus = row.getAttribute('data-status');
                if (selectedStatus === 'ALL' || rowStatus === selectedStatus) {
                    row.style.display = '';
                } else {
                    row.style.display = 'none';
                }
            });
        });
    }

    // Фильтрация (пользователи)
    const roleFilter = document.getElementById('roleFilter');
    if (roleFilter) {
        roleFilter.addEventListener('change', function() {
            const selectedRole = this.value;
            const rows = document.querySelectorAll('.user-row');

            rows.forEach(row => {
                const rowRole = row.getAttribute('data-role');
                if (selectedRole === 'ALL' || rowRole === selectedRole) {
                    row.style.display = '';
                } else {
                    row.style.display = 'none';
                }
            });
        });
    }
}


function initModalCleanup() {
    const addModal = document.getElementById('addModal');
    if (addModal) {
        addModal.addEventListener('hidden.bs.modal', function () {
            const form = this.querySelector('form');
            if (form) {
                form.reset();
            }
        });
    }

    const editModal = document.getElementById('editModal');
    if (editModal) {
        editModal.addEventListener('hidden.bs.modal', function () {
            const form = this.querySelector('form');
            if (form) {
                form.reset();
            }
        });
    }
}

function initBouquetsPage() {
    console.log('Setting up bouquets page handlers...');

    // Редактирование букета
    document.querySelectorAll('.edit-btn').forEach(button => {
        button.addEventListener('click', function() {
            const id = this.getAttribute('data-id');
            const name = this.getAttribute('data-name');
            const description = this.getAttribute('data-description') || '';
            const price = this.getAttribute('data-price');

            console.log('Editing bouquet:', {id, name, description, price});

            document.getElementById('editId').value = id;
            document.getElementById('editName').value = name || '';

            const editDescription = document.getElementById('editDescription');
            if (editDescription) {
                editDescription.value = description || '';
            }

            document.getElementById('editPrice').value = price || '';

            document.getElementById('editForm').action = '/admin/bouquets/edit/' + id;

            const editModal = new bootstrap.Modal(document.getElementById('editModal'));
            editModal.show();
        });
    });

    // Удаление букета
    document.querySelectorAll('.delete-btn').forEach(button => {
        button.addEventListener('click', function() {
            const id = this.getAttribute('data-id');
            const name = this.getAttribute('data-name');

            if (confirm(`Вы уверены, что хотите удалить букет "${name}"?`)) {
                submitForm('POST', `/admin/bouquets/delete/${id}`);
            }
        });
    });
}

function initFlowersPage() {
    console.log('Setting up flowers page handlers...');

    // Редактирование цветка
    document.querySelectorAll('.edit-btn').forEach(button => {
        button.addEventListener('click', function() {
            const id = this.getAttribute('data-id');
            const name = this.getAttribute('data-name');
            const description = this.getAttribute('data-description') || '';
            const price = this.getAttribute('data-price');

            console.log('Editing flower:', {id, name, description, price});

            document.getElementById('editId').value = id;
            document.getElementById('editName').value = name || '';

            const editDescription = document.getElementById('editDescription');
            if (editDescription) {
                editDescription.value = description || '';
            }

            document.getElementById('editPrice').value = price || '';

            document.getElementById('editForm').action = '/admin/flowers/edit/' + id;

            const editModal = new bootstrap.Modal(document.getElementById('editModal'));
            editModal.show();
        });
    });

    // Удаление цветка
    document.querySelectorAll('.delete-btn').forEach(button => {
        button.addEventListener('click', function() {
            const id = this.getAttribute('data-id');
            const name = this.getAttribute('data-name');

            if (confirm(`Вы уверены, что хотите удалить цветок "${name}"?`)) {
                submitForm('POST', `/admin/flowers/delete/${id}`);
            }
        });
    });
}

function initFeedsPage() {
    console.log('Setting up feeds page handlers...');

    // Редактирование ленты
    document.querySelectorAll('.edit-btn').forEach(button => {
        button.addEventListener('click', function() {
            const id = this.getAttribute('data-id');
            const name = this.getAttribute('data-name');
            const price = this.getAttribute('data-price');

            console.log('Editing feed:', {id, name, price});

            document.getElementById('editId').value = id;
            document.getElementById('editName').value = name || '';
            document.getElementById('editPrice').value = price || '';

            document.getElementById('editForm').action = '/admin/feed/edit/' + id;

            const editModal = new bootstrap.Modal(document.getElementById('editModal'));
            editModal.show();
        });
    });

    // Удаление ленты
    document.querySelectorAll('.delete-btn').forEach(button => {
        button.addEventListener('click', function() {
            const id = this.getAttribute('data-id');
            const name = this.getAttribute('data-name');

            if (confirm(`Вы уверены, что хотите удалить ленту "${name}"?`)) {
                submitForm('POST', `/admin/feed/delete/${id}`);
            }
        });
    });
}

function initPapersPage() {
    console.log('Setting up papers page handlers...');

    // Редактирование бумаги
    document.querySelectorAll('.edit-btn').forEach(button => {
        button.addEventListener('click', function() {
            const id = this.getAttribute('data-id');
            const name = this.getAttribute('data-name');
            const price = this.getAttribute('data-price');

            console.log('Editing paper:', {id, name, price});

            document.getElementById('editId').value = id;
            document.getElementById('editName').value = name || '';
            document.getElementById('editPrice').value = price || '';

            document.getElementById('editForm').action = '/admin/papers/edit/' + id;

            const editModal = new bootstrap.Modal(document.getElementById('editModal'));
            editModal.show();
        });
    });

    // Удаление бумаги
    document.querySelectorAll('.delete-btn').forEach(button => {
        button.addEventListener('click', function() {
            const id = this.getAttribute('data-id');
            const name = this.getAttribute('data-name');

            if (confirm(`Вы уверены, что хотите удалить бумагу "${name}"?`)) {
                submitForm('POST', `/admin/papers/delete/${id}`);
            }
        });
    });
}

function initUsersPage() {
    console.log('Setting up users page handlers...');

    // Сделать администратором
    document.querySelectorAll('.make-admin-btn').forEach(button => {
        button.addEventListener('click', function() {
            const userId = this.getAttribute('data-id');
            const username = this.getAttribute('data-username');

            if (confirm(`Назначить пользователя "${username}" администратором?`)) {
                submitForm('POST', `/admin/users/make-admin/${userId}`);
            }
        });
    });

    // Сделать пользователем
    document.querySelectorAll('.make-user-btn').forEach(button => {
        button.addEventListener('click', function() {
            const userId = this.getAttribute('data-id');
            const username = this.getAttribute('data-username');

            if (confirm(`Снять права администратора с пользователя "${username}"?`)) {
                submitForm('POST', `/admin/users/make-user/${userId}`);
            }
        });
    });

    // Удалить пользователя
    document.querySelectorAll('.delete-btn').forEach(button => {
        button.addEventListener('click', function() {
            const userId = this.getAttribute('data-id');
            const username = this.getAttribute('data-username');

            if (confirm(`Вы уверены, что хотите удалить пользователя "${username}"?`)) {
                submitForm('POST', `/admin/users/delete/${userId}`);
            }
        });
    });
}

function initOrdersPage() {
    console.log('Setting up orders page handlers...');

    document.querySelectorAll('.view-btn').forEach(button => {
        button.addEventListener('click', function() {
            const orderId = this.getAttribute('data-id');
            window.location.href = '/admin/orders/' + orderId + '/details';
        });
    });

    // Изменение статуса заказа
    document.querySelectorAll('.edit-btn').forEach(button => {
        button.addEventListener('click', function() {
            const orderId = this.getAttribute('data-id');
            const currentStatus = this.getAttribute('data-status');

            const csrfToken = document.querySelector('input[name="_csrf"]')?.value || '';

            const statusModalHTML = `
                <div class="modal fade" id="statusModal" tabindex="-1">
                    <div class="modal-dialog">
                        <div class="modal-content">
                            <div class="modal-header">
                                <h5 class="modal-title">Изменить статус заказа #${orderId}</h5>
                                <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                            </div>
                            <form method="post" action="/admin/orders/update-status/${orderId}">
                                <input type="hidden" name="_csrf" value="${csrfToken}">
                                <div class="modal-body">
                                    <div class="mb-3">
                                        <label for="statusSelect" class="form-label">Статус заказа</label>
                                        <select class="form-select" id="statusSelect" name="status" required>
                                            <option value="NEW" ${currentStatus === 'NEW' ? 'selected' : ''}>NEW</option>
                                            <option value="PROCESSING" ${currentStatus === 'PROCESSING' ? 'selected' : ''}>PROCESSING</option>
                                            <option value="COMPLETED" ${currentStatus === 'COMPLETED' ? 'selected' : ''}>COMPLETED</option>
                                            <option value="CANCELLED" ${currentStatus === 'CANCELLED' ? 'selected' : ''}>CANCELLED</option>
                                        </select>
                                    </div>
                                </div>
                                <div class="modal-footer">
                                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Отмена</button>
                                    <button type="submit" class="btn btn-primary">Сохранить</button>
                                </div>
                            </form>
                        </div>
                    </div>
                </div>
            `;

            const modalContainer = document.createElement('div');
            modalContainer.innerHTML = statusModalHTML;
            document.body.appendChild(modalContainer);

            const statusModal = document.getElementById('statusModal');
            const modal = new bootstrap.Modal(statusModal);
            modal.show();

            statusModal.addEventListener('hidden.bs.modal', function() {
                modalContainer.remove();
            });
        });
    });
}

function submitForm(method, url) {
    console.log('Submitting form:', method, url);

    const form = document.createElement('form');
    form.method = method;
    form.action = url;
    form.style.display = 'none';

    const csrfToken = document.querySelector('input[name="_csrf"]')?.value;
    if (csrfToken) {
        const csrfInput = document.createElement('input');
        csrfInput.type = 'hidden';
        csrfInput.name = '_csrf';
        csrfInput.value = csrfToken;
        form.appendChild(csrfInput);
    }

    document.body.appendChild(form);
    console.log('Form created, submitting...');
    form.submit();
}

function previewNewImage(input) {
    const preview = document.getElementById('newImagePreview');
    const placeholder = document.getElementById('newImagePlaceholder');
    const allowedTypes = ['image/jpeg', 'image/png', 'image/gif', 'image/webp'];

    if (input.files && input.files[0]) {
        const file = input.files[0];

        if (!allowedTypes.includes(file.type)) {
            alert('Недопустимый формат файла. Разрешены: JPG, PNG, GIF, WebP');
            input.value = '';
            preview.style.display = 'none';
            placeholder.style.display = 'flex';
            return;
        }
        if (file.size > 5 * 1024 * 1024) {
            alert('Файл слишком большой. Максимальный размер: 5MB');
            input.value = '';
            preview.style.display = 'none';
            placeholder.style.display = 'flex';
            return;
        }

        const reader = new FileReader();

        reader.onload = function(e) {
            preview.src = e.target.result;
            preview.style.display = 'block';
            placeholder.style.display = 'none';
        };

        reader.readAsDataURL(file);
    } else {
        preview.style.display = 'none';
        placeholder.style.display = 'flex';
    }
}

function initFormValidation() {
    const form = document.querySelector('form');

    if (!form) return;

    form.addEventListener('submit', function(event) {
        let isValid = true;

        const requiredFields = form.querySelectorAll('[required]');
        requiredFields.forEach(field => {
            if (!field.value.trim()) {
                field.classList.add('is-invalid');
                isValid = false;
            } else {
                field.classList.remove('is-invalid');
            }
        });

        const priceField = form.querySelector('#price');
        if (priceField && priceField.value) {
            const price = parseFloat(priceField.value);
            if (price < 0.01 || price > 999999.99) {
                priceField.classList.add('is-invalid');
                isValid = false;
            }
        }

        if (!isValid) {
            event.preventDefault();
            event.stopPropagation();
        }
    });

    form.querySelectorAll('input, textarea').forEach(field => {
        field.addEventListener('input', function() {
            this.classList.remove('is-invalid');
        });
    });
}

document.addEventListener('DOMContentLoaded', function() {
    initFormValidation();
});