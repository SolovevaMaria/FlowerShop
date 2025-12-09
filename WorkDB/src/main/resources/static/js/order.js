document.addEventListener('DOMContentLoaded', function() {
    console.log('Checkout page loaded');
    displayOrderItems();
    initToggleHandlers();
});

function getOrderData() {
    try {
        if (typeof window.getBasket === 'function') {
            const basket = window.getBasket();
            return {
                items: basket.items || [],
                total: basket.totalAmount || 0,
                totalItems: basket.totalItems || 0
            };
        }

        const basket = JSON.parse(localStorage.getItem('basket')) || { items: [] };
        return {
            items: basket.items || [],
            total: basket.totalAmount || basket.items.reduce((sum, item) => sum + (item.price * item.quantity), 0) || 0,
            totalItems: basket.totalItems || basket.items.reduce((sum, item) => sum + (item.quantity || 0), 0) || 0
        };
    } catch (error) {
        console.error('Error getting basket data:', error);
        return { items: [], total: 0, totalItems: 0 };
    }
}

function displayOrderItems() {
    const orderItemsContainer = document.getElementById('order-items-container');
    const orderTotalEl = document.getElementById('order-total');
    const submitBtn = document.getElementById('submit-order-btn');

    const orderData = getOrderData();
    const basketItems = orderData.items;
    const totalAmount = orderData.total;

    console.log('Basket items for order:', basketItems);
    console.log('Total amount:', totalAmount);

    if (!basketItems || basketItems.length === 0) {
        orderItemsContainer.innerHTML = '<div class="empty-order">Корзина пуста</div>';
        orderTotalEl.textContent = '0';
        if (submitBtn) submitBtn.disabled = true;
        return;
    }

    if (submitBtn) submitBtn.disabled = false;

    let itemsHTML = '';
    basketItems.forEach(item => {
        const itemTotal = (item.price || 0) * (item.quantity || 1);
        itemsHTML += `
            <div class="order-item">
                <span><strong>${item.productName || 'Без названия'}</strong> × ${item.quantity || 1}</span>
                <span>${itemTotal.toFixed(2)} руб</span>
            </div>
        `;
    });

    orderItemsContainer.innerHTML = itemsHTML;
    orderTotalEl.textContent = totalAmount.toFixed(2);
}

function initToggleHandlers() {
    document.querySelectorAll('#payment-method .toggle-btn').forEach(btn => {
        btn.addEventListener('click', function() {
            document.querySelectorAll('#payment-method .toggle-btn').forEach(b => b.classList.remove('active'));
            this.classList.add('active');

            document.querySelectorAll('#payment-method ~ .hidden-section, #payment-method + .hidden-section').forEach(section => {
                section.classList.remove('active');
            });

            const targetId = this.getAttribute('data-target');
            const targetElement = document.getElementById(targetId);
            if (targetElement) {
                targetElement.classList.add('active');
            }
        });
    });

    document.querySelectorAll('#delivery-method .toggle-btn').forEach(btn => {
        btn.addEventListener('click', function() {
            document.querySelectorAll('#delivery-method .toggle-btn').forEach(b => b.classList.remove('active'));
            this.classList.add('active');

            document.querySelectorAll('#delivery-method ~ .hidden-section, #delivery-method + .hidden-section').forEach(section => {
                section.classList.remove('active');
            });

            const targetId = this.getAttribute('data-target');
            const targetElement = document.getElementById(targetId);
            if (targetElement) {
                targetElement.classList.add('active');
            }
        });
    });
}

window.processPayment = function() {
    const cardNumber = document.querySelector('#card-payment input[placeholder="Номер карты"]')?.value;
    const cvc = document.querySelector('#card-payment input[placeholder="CVC"]')?.value;

    if (!cardNumber || cardNumber.length !== 16) {
        alert('Пожалуйста, введите корректный номер карты (16 цифр)');
        return;
    }

    if (!cvc || cvc.length !== 3) {
        alert('Пожалуйста, введите корректный CVC код (3 цифры)');
        return;
    }

    alert('Оплата картой успешно обработана!');
}

window.submitOrder = function() {
    const form = document.getElementById('order-form');
    if (!form.checkValidity()) {
        alert('Пожалуйста, заполните все обязательные поля');
        form.reportValidity();
        return;
    }

    const orderData = getOrderData();
    const basketItems = orderData.items;

    if (basketItems.length === 0) {
        alert('Корзина пуста');
        return;
    }

    const firstName = form.querySelector('[name="firstName"]').value;
    const lastName = form.querySelector('[name="lastName"]').value;
    const phone = form.querySelector('[name="phone"]').value;
    const email = form.querySelector('[name="email"]').value;
    const address = form.querySelector('[name="address"]')?.value || '';
    const comment = form.querySelector('[name="comment"]')?.value || '';
    const paymentMethod = document.querySelector('#payment-method .toggle-btn.active').textContent;
    const deliveryMethod = document.querySelector('#delivery-method .toggle-btn.active').textContent;

    const orderDetails = {
        customer: `${firstName} ${lastName}`,
        phone: phone,
        email: email,
        address: address || 'Самовывоз',
        deliveryMethod: deliveryMethod,
        paymentMethod: paymentMethod,
        comment: comment,
        items: basketItems.map(item => ({
            productId: item.id,
            productName: item.productName,
            productType: item.productType,
            price: item.price,
            quantity: item.quantity,
            photoUrl: item.photoUrl
        })),
        totalAmount: orderData.total,
        orderNumber: 'ORD' + Date.now().toString().slice(-6) + Math.floor(Math.random() * 1000).toString().padStart(3, '0'),
        orderDate: new Date().toLocaleString('ru-RU')
    };

    console.log('Order details (только для демонстрации, не отправляется на сервер):', orderDetails);

    const submitBtn = document.getElementById('submit-order-btn');
    const originalText = submitBtn.textContent;
    submitBtn.textContent = 'Оформление...';
    submitBtn.disabled = true;

    setTimeout(() => {
        let orderMessage = `✅ Ваш заказ №${orderDetails.orderNumber} успешно принят!\n\n`;
        orderMessage += `👤 Клиент: ${orderDetails.customer}\n`;
        orderMessage += `📱 Телефон: ${orderDetails.phone}\n`;
        orderMessage += `📧 Email: ${orderDetails.email}\n`;
        orderMessage += `📍 Способ получения: ${orderDetails.deliveryMethod}\n`;

        if (address && deliveryMethod === 'Доставка') {
            orderMessage += `🏠 Адрес доставки: ${orderDetails.address}\n`;
        }

        orderMessage += `💳 Способ оплаты: ${orderDetails.paymentMethod}\n`;

        if (comment) {
            orderMessage += `💬 Комментарий: ${orderDetails.comment}\n`;
        }

        orderMessage += `\n📦 Состав заказа:\n`;

        basketItems.forEach((item, index) => {
            const itemTotal = item.price * item.quantity;
            orderMessage += `   ${index + 1}. ${item.productName} × ${item.quantity} = ${itemTotal.toFixed(2)} руб\n`;
        });

        orderMessage += `\n💰 Итого: ${orderDetails.totalAmount.toFixed(2)} руб\n`;
        orderMessage += `📅 Дата оформления: ${orderDetails.orderDate}\n\n`;
        orderMessage += `📞 Ожидайте звонка оператора для подтверждения заказа в течение 15 минут!\n`;
        orderMessage += `🌸 Спасибо за ваш заказ!`;

        alert(orderMessage);

        if (typeof window.clearBasket === 'function') {
            window.clearBasket();
        } else {
            localStorage.removeItem('basket');
            updateCartCount();
        }

        submitBtn.textContent = originalText;
        submitBtn.disabled = false;

        console.log('Возвращаемся на 2 страницы назад...');
        console.log('История браузера содержит записей:', window.history.length);

        if (window.history.length > 2) {
            window.history.go(-2);
        } else {
            console.log('В истории мало записей, пробуем перейти на главную...');

            const homeLink = document.querySelector('a[href="/"]') ||
                document.querySelector('a.back-btn[href]') ||
                document.querySelector('a[th\\:href="@{/}"]');

            if (homeLink && homeLink.href) {
                console.log('Найдена ссылка на главную:', homeLink.href);
                window.location.href = homeLink.href;
            } else {
                console.log('Ссылка не найдена, пробуем переход на /');
                window.location.href = '/';
            }
        }

    }, 1500);
}

function updateCartCount() {
    try {
        const basket = JSON.parse(localStorage.getItem('basket')) || { items: [] };
        const totalItems = basket.items ?
            basket.items.reduce((sum, item) => sum + (item.quantity || 0), 0) : 0;

        const badges = document.querySelectorAll('.cart-badge, .cart-count, .basket-count');
        badges.forEach(badge => {
            badge.textContent = totalItems;
            badge.style.display = totalItems > 0 ? 'inline-block' : 'none';
        });

        return totalItems;
    } catch (error) {
        console.error('Error updating cart count:', error);
        return 0;
    }
}
