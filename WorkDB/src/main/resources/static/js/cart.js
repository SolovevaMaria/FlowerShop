console.log('=== LOADING CART.JS ===');

document.addEventListener('click', function(e) {
    if (e.target.classList.contains('add-to-cart') ||
        e.target.closest('.add-to-cart')) {

        const button = e.target.classList.contains('add-to-cart') ?
            e.target : e.target.closest('.add-to-cart');

        e.preventDefault();
        e.stopPropagation();

        let productId = button.getAttribute('data-product-id');
        let productName = button.getAttribute('data-product-name');
        const productPrice = parseFloat(button.getAttribute('data-product-price') || '0');
        const productType = button.getAttribute('data-product-type') || 'BOUQUET';

        const productCard = button.closest('.product-card');
        let productDescription = '';
        if (productCard) {
            const descElement = productCard.querySelector('.product-description');
            if (descElement) {
                productDescription = descElement.textContent || '';
            }
        }
        console.log('Adding to cart:', {
            id: productId,
            name: productName,
            price: productPrice,
            type: productType,
            description: productDescription
        });

        addToBasket({
            id: productId,
            name: productName,
            price: productPrice,
            type: productType,
            description: productDescription
        }, button);
    }
});

function addToBasket(product, button = null) {
    try {
        console.log('Adding to basket:', product);

        let basket = JSON.parse(localStorage.getItem('basket')) || {
            items: [],
            totalItems: 0,
            totalAmount: 0
        };

        if (!Array.isArray(basket.items)) {
            basket.items = [];
        }

        const uniqueId = `${product.type}_${product.id}`;

        const existingIndex = basket.items.findIndex(item =>
            item.uniqueId === uniqueId
        );

        if (existingIndex !== -1) {
            basket.items[existingIndex].quantity += 1;
            console.log('Increased quantity for existing item');
        } else {
            basket.items.push({
                id: product.id,
                uniqueId: uniqueId,
                productName: product.name,
                price: product.price,
                productType: product.type,
                description: product.description || '',
                quantity: 1,
                addedAt: new Date().toISOString()
            });
            console.log('Added new item to basket');
        }

        basket.totalItems = basket.items.reduce((sum, item) => sum + item.quantity, 0);
        basket.totalAmount = basket.items.reduce((sum, item) => sum + (item.price * item.quantity), 0);

        localStorage.setItem('basket', JSON.stringify(basket));
        console.log('Basket saved:', basket);

        if (button) {
            const originalText = button.innerHTML;
            button.innerHTML = '<span class="check-icon">✓</span> Добавлено';
            button.classList.remove('btn-primary');
            button.classList.add('btn-success');
            button.disabled = true;

            setTimeout(() => {
                button.innerHTML = originalText;
                button.classList.remove('btn-success');
                button.classList.add('btn-primary');
                button.disabled = false;
            }, 2000);
        }

        updateCartCount();

        showNotification(`"${product.name}" добавлен в корзину!`);

        sendToServerBasket(product);

    } catch (error) {
        console.error('Error adding to basket:', error);
        showNotification('Ошибка при добавлении в корзину', 'error');
    }
}

function sendToServerBasket(product) {
    try {
        const basketItemDTO = {
            productType: product.type || 'BOUQUET',
            productId: product.id ? parseInt(product.id) : 0,
            productName: product.name || 'Без названия',
            price: product.price || 0.0,
            quantity: 1
        };

        console.log('Sending to server:', basketItemDTO);

        fetch('/basket/add', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'X-Requested-With': 'XMLHttpRequest'
            },
            body: JSON.stringify(basketItemDTO)
        })
            .then(response => {
                if (!response.ok) {
                    if (response.status === 401) {
                        console.log('User not authenticated, item saved locally only');
                        return;
                    }
                    throw new Error(`HTTP error! status: ${response.status}`);
                }
                return response.text();
            })
            .then(data => {
                console.log('Server response:', data);
            })
            .catch(error => {
                console.log('Server error (normal for guests):', error.message);
            });

    } catch (error) {
        console.error('Error in sendToServerBasket:', error);
    }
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

function showNotification(message, type = 'success') {
    document.querySelectorAll('.cart-notification').forEach(n => n.remove());

    const notification = document.createElement('div');
    notification.className = 'cart-notification';
    notification.style.cssText = `
        position: fixed;
        top: 80px;
        right: 20px;
        padding: 15px 20px;
        border-radius: 8px;
        background: ${type === 'error' ? '#dc3545' : '#28a745'};
        color: white;
        z-index: 10000;
        font-size: 14px;
        box-shadow: 0 4px 12px rgba(0,0,0,0.15);
        animation: slideIn 0.3s ease;
    `;

    notification.textContent = message;
    document.body.appendChild(notification);

    setTimeout(() => {
        notification.style.animation = 'slideOut 0.3s ease';
        setTimeout(() => notification.remove(), 300);
    }, 3000);
}

function getBasket() {
    try {
        const basketStr = localStorage.getItem('basket');
        if (!basketStr) return { items: [] };

        const basket = JSON.parse(basketStr);

        if (!basket.items) {
            basket.items = [];
        }

        return basket;
    } catch (error) {
        console.error('Error getting basket:', error);
        return { items: [] };
    }
}

document.addEventListener('DOMContentLoaded', function() {
    console.log('DOM loaded, updating cart count');
    updateCartCount();

    if (window.location.pathname.includes('/basket')) {
        console.log('On basket page, initializing...');
        initializeBasketPage();
    }
});

window.addToBasket = addToBasket;
window.updateCartCount = updateCartCount;
window.showNotification = showNotification;
window.getBasket = getBasket;

function initializeBasketPage() {
    console.log('Initializing basket page...');

    addBasketStyles();

    const basket = getBasket();
    console.log('Basket items:', basket.items);
    updateBasketPageDisplay(basket);

    initClearButton();
}

function addBasketStyles() {
    if (document.getElementById('basket-styles')) return;

    const style = document.createElement('style');
    style.id = 'basket-styles';
    style.textContent = `
        /* Стили для круглых розовых кнопок в корзине */
        .quantity-controls {
            display: flex;
            align-items: center;
            gap: 12px;
            margin: 10px 0;
        }
        
        .quantity-controls button {
            width: 45px;
            height: 45px;
            border: none;
            background: linear-gradient(135deg, #e91e63, #ff4081);
            color: white;
            border-radius: 50%;
            cursor: pointer;
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 24px;
            font-weight: bold;
            transition: all 0.3s ease;
            box-shadow: 0 4px 12px rgba(233, 30, 99, 0.3);
            position: relative;
            overflow: hidden;
        }
        
        .quantity-controls button:hover {
            background: linear-gradient(135deg, #d81b60, #f50057);
            transform: scale(1.1);
            box-shadow: 0 6px 16px rgba(233, 30, 99, 0.4);
        }
        
        .quantity-controls input {
            width: 70px;
            height: 45px;
            text-align: center;
            border: 2px solid #e91e63;
            border-radius: 12px;
            padding: 8px;
            font-size: 18px;
            font-weight: bold;
            color: #333;
            margin: 0 5px;
            background: white;
            transition: all 0.3s ease;
        }
        
        .quantity-controls input:focus {
            border-color: #ff4081;
            box-shadow: 0 0 0 0.2rem rgba(233, 30, 99, 0.25);
            outline: none;
        }
        
        /* Кнопка удалить - круглая розовая */
        .remove-btn {
            width: 45px;
            height: 45px;
            background: linear-gradient(135deg, #e91e63, #ff4081);
            color: white;
            border: none;
            border-radius: 50%;
            cursor: pointer;
            font-size: 24px;
            font-weight: bold;
            transition: all 0.3s ease;
            display: flex;
            align-items: center;
            justify-content: center;
            box-shadow: 0 4px 12px rgba(233, 30, 99, 0.3);
            position: relative;
            overflow: hidden;
            padding: 0;
            margin-left: 20px;
        }
        
        .remove-btn:hover {
            background: linear-gradient(135deg, #d81b60, #f50057);
            transform: scale(1.1);
            box-shadow: 0 6px 16px rgba(233, 30, 99, 0.4);
        }
        
        .remove-btn::before {
            content: '×';
            display: block;
            font-size: 28px;
            line-height: 1;
        }
        
        /* Кнопка очистки корзины */
        #clear-basket-btn {
            background: linear-gradient(135deg, #e91e63, #c2185b);
            color: white;
            border: none;
            padding: 15px 40px;
            border-radius: 25px;
            font-size: 16px;
            font-weight: 500;
            cursor: pointer;
            transition: all 0.3s ease;
            box-shadow: 0 4px 15px rgba(233, 30, 99, 0.3);
            display: inline-flex;
            align-items: center;
            gap: 10px;
        }
        
        #clear-basket-btn:hover {
            transform: translateY(-3px);
            box-shadow: 0 8px 25px rgba(233, 30, 99, 0.4);
            background: linear-gradient(135deg, #c2185b, #9c0d3d);
        }
        
        /* Стили для элементов корзины - БЕЗ КАРТИНКИ */
        .basket-item {
            display: flex;
            align-items: flex-start;
            justify-content: space-between;
            padding: 20px;
            border: 1px solid #e0e0e0;
            border-radius: 15px;
            background: white;
            margin-bottom: 15px;
            box-shadow: 0 2px 8px rgba(0,0,0,0.05);
        }
        
        .item-content {
            display: flex;
            flex-direction: column;
            flex-grow: 1;
        }
        
        .item-details {
            flex-grow: 1;
        }
        
        .item-details h4 {
            margin: 0 0 10px 0;
            font-size: 18px;
            color: #333;
        }
        
        .item-description {
            color: #666;
            font-size: 14px;
            margin-bottom: 10px;
            line-height: 1.4;
        }
        
        .item-price {
            color: #e91e63;
            font-weight: bold;
            font-size: 18px;
            margin-bottom: 10px;
        }
        
        .item-total {
            color: #333;
            font-weight: bold;
            font-size: 16px;
            margin-left: 15px;
        }
        
        /* Адаптивность для мобильных */
        @media (max-width: 768px) {
            .quantity-controls button,
            .remove-btn {
                width: 40px;
                height: 40px;
                font-size: 20px;
            }
            
            .quantity-controls input {
                width: 60px;
                height: 40px;
                font-size: 16px;
            }
            
            .basket-item {
                padding: 15px;
                flex-direction: column;
                align-items: stretch;
            }
            
            .item-content {
                margin-bottom: 15px;
            }
            
            .remove-btn {
                margin-left: 0;
                align-self: flex-end;
            }
        }
    `;
    document.head.appendChild(style);
}

function updateBasketPageDisplay(basket) {
    const container = document.getElementById('basket-content');
    const emptyMsg = document.getElementById('empty-basket-message');
    const summary = document.getElementById('basket-summary');
    const clearBtn = document.getElementById('clear-basket-btn');

    if (!container) {
        console.error('Basket container not found!');
        return;
    }

    if (!basket || !basket.items || basket.items.length === 0) {
        if (emptyMsg) emptyMsg.style.display = 'block';
        if (summary) summary.style.display = 'none';
        if (clearBtn) clearBtn.style.display = 'none';
        container.innerHTML = '';
        return;
    }

    if (emptyMsg) emptyMsg.style.display = 'none';
    if (summary) summary.style.display = 'block';
    if (clearBtn) clearBtn.style.display = 'block';

    let html = '';
    basket.items.forEach((item, index) => {
        const totalPrice = (item.price || 0) * (item.quantity || 1);
        const description = item.description || '';

        html += `
            <div class="basket-item" data-item-id="${item.id}">
                <div class="item-content">
                    <div class="item-details">
                        <h4>${item.productName || 'Товар'}</h4>
                        ${description ? `<div class="item-description">${description}</div>` : ''}
                        <div class="item-price">${item.price || 0} руб/шт</div>
                        <div class="quantity-controls">
                            <button class="quantity-btn" onclick="changeBasketQuantity(${index}, -1)">-</button>
                            <input type="number" class="quantity-input" value="${item.quantity || 1}" 
                                   min="1" max="99" onchange="changeBasketQuantityByInput(${index}, this.value)">
                            <button class="quantity-btn" onclick="changeBasketQuantity(${index}, 1)">+</button>
                            <span class="item-total">${totalPrice.toFixed(2)} руб</span>
                        </div>
                    </div>
                </div>
                <button class="remove-btn" onclick="removeBasketItem(${index})"></button>
            </div>
        `;
    });

    container.innerHTML = html;
    updateBasketSummary(basket);
}

function changeBasketQuantity(index, delta) {
    const basketStr = localStorage.getItem('basket');
    if (!basketStr) return;

    try {
        const basket = JSON.parse(basketStr);
        if (!basket || !basket.items || !basket.items[index]) return;

        const newQuantity = (basket.items[index].quantity || 1) + delta;

        if (newQuantity < 1) {
            removeBasketItem(index);
            return;
        }

        if (newQuantity > 99) {
            basket.items[index].quantity = 99;
            showNotification('Максимальное количество - 99 шт', 'info');
        } else {
            basket.items[index].quantity = newQuantity;
        }

        basket.totalItems = basket.items.reduce((sum, item) => sum + (item.quantity || 0), 0);
        basket.totalAmount = basket.items.reduce((sum, item) => sum + ((item.price || 0) * (item.quantity || 1)), 0);

        localStorage.setItem('basket', JSON.stringify(basket));

        updateBasketPageDisplay(basket);
        updateCartCount();

        showNotification('Количество изменено', 'success');
    } catch (error) {
        console.error('Error changing quantity:', error);
        showNotification('Ошибка при изменении количества', 'error');
    }
}

function changeBasketQuantityByInput(index, newValue) {
    const basketStr = localStorage.getItem('basket');
    if (!basketStr) return;

    try {
        const basket = JSON.parse(basketStr);
        if (!basket || !basket.items || !basket.items[index]) return;

        newValue = parseInt(newValue);
        if (isNaN(newValue) || newValue < 1) newValue = 1;
        if (newValue > 99) newValue = 99;

        const delta = newValue - (basket.items[index].quantity || 1);
        if (delta !== 0) {
            changeBasketQuantity(index, delta);
        }
    } catch (error) {
        console.error('Error changing quantity by input:', error);
        showNotification('Ошибка при изменении количества', 'error');
    }
}

function removeBasketItem(index) {
    const basketStr = localStorage.getItem('basket');
    if (!basketStr) return;

    try {
        const basket = JSON.parse(basketStr);
        if (!basket || !basket.items || !basket.items[index]) return;

        const itemName = basket.items[index].productName || 'Товар';
        basket.items.splice(index, 1);

        basket.totalItems = basket.items.reduce((sum, item) => sum + (item.quantity || 0), 0);
        basket.totalAmount = basket.items.reduce((sum, item) => sum + ((item.price || 0) * (item.quantity || 1)), 0);

        localStorage.setItem('basket', JSON.stringify(basket));

        updateBasketPageDisplay(basket);
        updateCartCount();

        showNotification(`"${itemName}" удален из корзины`, 'success');
    } catch (error) {
        console.error('Error removing item:', error);
        showNotification('Ошибка при удалении товара', 'error');
    }
}

function updateBasketSummary(basket) {
    const totalItemsEl = document.getElementById('total-items');
    const itemsTotalEl = document.getElementById('items-total');
    const deliveryCostEl = document.getElementById('delivery-cost');
    const totalCostEl = document.getElementById('total-cost');

    const totalItems = basket.items ? basket.items.reduce((sum, item) => sum + (item.quantity || 0), 0) : 0;
    const totalAmount = basket.items ? basket.items.reduce((sum, item) => sum + ((item.price || 0) * (item.quantity || 1)), 0) : 0;

    const deliveryCost = totalAmount >= 3000 ? 0 : 300;
    const totalWithDelivery = totalAmount + deliveryCost;

    if (totalItemsEl) totalItemsEl.textContent = totalItems;
    if (itemsTotalEl) itemsTotalEl.textContent = totalAmount.toFixed(2);
    if (deliveryCostEl) deliveryCostEl.textContent = deliveryCost.toFixed(2);
    if (totalCostEl) totalCostEl.textContent = totalWithDelivery.toFixed(2);
}

function initClearButton() {
    const clearBtn = document.getElementById('clear-basket-btn');
    if (clearBtn) {
        clearBtn.addEventListener('click', function(e) {
            e.preventDefault();
            if (confirm('Вы уверены, что хотите очистить всю корзину?')) {
                try {
                    localStorage.removeItem('basket');
                    updateBasketPageDisplay({ items: [] });
                    updateCartCount();
                    showNotification('Корзина очищена', 'success');
                } catch (error) {
                    console.error('Error clearing basket:', error);
                    showNotification('Ошибка при очистке корзины', 'error');
                }
            }
        });
    }
}

window.changeBasketQuantity = changeBasketQuantity;
window.changeBasketQuantityByInput = changeBasketQuantityByInput;
window.removeBasketItem = removeBasketItem;