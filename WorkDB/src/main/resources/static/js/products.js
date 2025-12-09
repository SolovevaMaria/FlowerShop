document.addEventListener('DOMContentLoaded', function() {
    initProductsFilters();
});

function initProductsFilters() {
    const categoryFilter = document.getElementById('category-filter');
    const priceFilter = document.getElementById('price-filter');
    const sortFilter = document.getElementById('sort-filter');
    const filterBtn = document.querySelector('.filter-btn');
    const productsGrid = document.querySelector('.products-grid');

    let originalProductCards = null;

    function getProductCards() {
        return document.querySelectorAll('.product-card');
    }

    function getPriceFromElement(priceElement) {
        if (!priceElement) {
            console.log('Элемент цены не найден');
            return 0;
        }

        const priceText = priceElement.textContent.trim();
        console.log('Исходный текст цены:', priceText);

        const cleanPriceText = priceText.replace(/[^\d.]/g, '');
        console.log('Очищенный текст:', cleanPriceText);

        const price = parseFloat(cleanPriceText);
        console.log('Преобразованная цена:', price, 'isNaN:', isNaN(price));

        return isNaN(price) ? 0 : price;
    }

    function reattachCartButtons() {
        const cartButtons = document.querySelectorAll('.add-to-cart');
        cartButtons.forEach(button => {
            const newButton = button.cloneNode(true);
            button.parentNode.replaceChild(newButton, button);

            newButton.addEventListener('click', function() {
                const productId = this.getAttribute('data-product-id');
                const productName = this.getAttribute('data-product-name');
                const productPrice = this.getAttribute('data-product-price');
                const productType = this.getAttribute('data-product-type');
                const productImage = this.getAttribute('data-product-image');

                if (window.addToCart) {
                    window.addToCart(productId, productName, productPrice, productType, productImage);
                } else {
                    console.log('Добавление в корзину:', {
                        id: productId,
                        name: productName,
                        price: productPrice,
                        type: productType,
                        image: productImage
                    });
                }
            });
        });
    }

    function updatePaginationVisibility(show) {
        const paginationContainer = document.querySelector('.pagination-container');
        if (paginationContainer) {
            paginationContainer.style.display = show ? 'block' : 'none';
        }
    }

    function applyFilters() {
        // const selectedCategory = categoryFilter ? categoryFilter.value : 'all';
        const selectedPrice = priceFilter ? priceFilter.value : 'all';
        const selectedSort = sortFilter ? sortFilter.value : 'popular';

        console.log('Применение фильтров:', {selectedPrice, selectedSort});

        if (!originalProductCards || originalProductCards.length === 0) {
            const cards = getProductCards();
            console.log('Найдено карточек:', cards.length);
            originalProductCards = Array.from(cards);

            console.log('=== ВСЕ ЦЕНЫ НА СТРАНИЦЕ ===');
            originalProductCards.forEach((card, index) => {
                const priceElement = card.querySelector('.product-price');
                const title = card.querySelector('.product-title').textContent;
                const price = getPriceFromElement(priceElement);
                console.log(`${index + 1}. "${title}" - ${priceElement?.textContent} -> ${price}`);
            });
            console.log('=== КОНЕЦ СПИСКА ЦЕН ===');
        }

        let filteredProducts = originalProductCards.slice();

        // if (selectedCategory !== 'all') {
        //     filteredProducts = filteredProducts.filter(card => {
        //         const title = card.querySelector('.product-title').textContent.toLowerCase();
        //         const description = card.querySelector('.product-description')?.textContent.toLowerCase() || '';
        //
        //         const categoryKeywords = {
        //             'carnations': ['гвоздик', 'гвоздики', 'гвоздикой', 'гвоздиками', 'carnation'],
        //             'gerberas': ['гербер', 'герберы', 'герберой', 'герберами', 'gerbera'],
        //             'hydrangeas': ['гортенз', 'гортензии', 'гортензией', 'гортензиями', 'hydrangea'],
        //             'lilies': ['лили', 'лилии', 'лилией', 'лилиями', 'lily'],
        //             'orchids': ['орхиде', 'орхидеи', 'орхидеей', 'орхидеями', 'orchid'],
        //             'roses': ['роз', 'розы', 'розой', 'розами', 'rose'],
        //             'tulips': ['тюльпан', 'тюльпаны', 'тюльпаном', 'тюльпанами', 'tulip'],
        //             'chrysanthemums': ['хризантем', 'хризантемы', 'хризантемой', 'хризантемами', 'chrysanthemum'],
        //             'freesia': ['фрези', 'фрезии', 'фрезией', 'фрезиями', 'freesia']
        //         };
        //
        //         const keywords = categoryKeywords[selectedCategory] || [];
        //         const found = keywords.some(keyword =>
        //             title.includes(keyword) || description.includes(keyword)
        //         );
        //
        //         if (selectedCategory !== 'all') {
        //             console.log(`Категория ${selectedCategory}: "${title}" - найдено: ${found}`);
        //         }
        //
        //         return found;
        //     });
        // }

        if (selectedPrice !== 'all') {
            console.log('=== ФИЛЬТРАЦИЯ ПО ЦЕНЕ ' + selectedPrice + ' ===');

            filteredProducts = filteredProducts.filter(card => {
                const priceElement = card.querySelector('.product-price');
                const title = card.querySelector('.product-title').textContent;
                const price = getPriceFromElement(priceElement);

                let result = true;
                switch (selectedPrice) {
                    case '0-2000':
                        result = price > 0 && price <= 2000;
                        break;
                    case '2000-3000':
                        result = price > 2000 && price <= 3000;
                        break;
                    case '3000-5000':
                        result = price > 3000 && price <= 5000;
                        break;
                    case '5000+':
                        result = price > 5000;
                        break;
                }

                console.log(`"${title}": ${price} (${priceElement?.textContent}) - диапазон ${selectedPrice}: ${result}`);
                return result;
            });

            console.log('После фильтрации по цене осталось:', filteredProducts.length);
        }

        filteredProducts.sort((a, b) => {
            const priceA = getPriceFromElement(a.querySelector('.product-price'));
            const priceB = getPriceFromElement(b.querySelector('.product-price'));
            const nameA = a.querySelector('.product-title').textContent;
            const nameB = b.querySelector('.product-title').textContent;

            switch (selectedSort) {
                case 'price-low': return priceA - priceB;
                case 'price-high': return priceB - priceA;
                case 'name': return nameA.localeCompare(nameB);
                default: return 0;
            }
        });

        console.log('После фильтрации осталось карточек:', filteredProducts.length);

        productsGrid.innerHTML = '';

        if (filteredProducts.length === 0) {
            productsGrid.innerHTML = `
                <div class="no-products" style="grid-column: 1 / -1; text-align: center; padding: 40px;">
                    <h3>Товары не найдены</h3>
                    <p>Попробуйте изменить параметры фильтрации</p>
                </div>
            `;
            updatePaginationVisibility(false);
        } else {
            const fragment = document.createDocumentFragment();
            filteredProducts.forEach(card => {
                const clonedCard = card.cloneNode(true);
                fragment.appendChild(clonedCard);
            });
            productsGrid.appendChild(fragment);

            setTimeout(() => reattachCartButtons(), 0);

            updatePaginationVisibility(true);
        }

    }

    const filterContainer = document.querySelector('.filters-container');
    if (filterContainer) {
        const resetBtn = document.createElement('button');
        resetBtn.className = 'btn reset-btn';
        resetBtn.textContent = 'Сбросить фильтры';
        resetBtn.style.cssText = `
            padding: 12px 25px;
            background: linear-gradient(135deg, #6c757d, #495057);
            color: white;
            border: none;
            border-radius: 15px;
            font-size: 14px;
            font-weight: 600;
            cursor: pointer;
            transition: all 0.3s ease;
            box-shadow: 0 4px 15px rgba(108, 117, 125, 0.3);
            white-space: nowrap;
            align-self: flex-end;
            margin-top: 8px;
        `;

        resetBtn.addEventListener('mouseenter', function() {
            this.style.background = 'linear-gradient(135deg, #5a6268, #343a40)';
            this.style.transform = 'translateY(-3px)';
            this.style.boxShadow = '0 8px 25px rgba(108, 117, 125, 0.4)';
        });

        resetBtn.addEventListener('mouseleave', function() {
            this.style.background = 'linear-gradient(135deg, #6c757d, #495057)';
            this.style.transform = 'translateY(0)';
            this.style.boxShadow = '0 4px 15px rgba(108, 117, 125, 0.3)';
        });

        resetBtn.addEventListener('click', function() {

            if (categoryFilter) categoryFilter.value = 'all';
            if (priceFilter) priceFilter.value = 'all';
            if (sortFilter) sortFilter.value = 'popular';

            if (originalProductCards) {
                const productsGrid = document.querySelector('.products-grid');
                productsGrid.innerHTML = '';

                const fragment = document.createDocumentFragment();
                originalProductCards.forEach(card => {
                    const clonedCard = card.cloneNode(true);
                    fragment.appendChild(clonedCard);
                });
                productsGrid.appendChild(fragment);

                setTimeout(() => reattachCartButtons(), 0);

                updatePaginationVisibility(true);
            }
        });

        filterContainer.appendChild(resetBtn);
    }

    if (filterBtn) {
        filterBtn.addEventListener('click', applyFilters);
    }

    if (sortFilter) {
        sortFilter.addEventListener('change', applyFilters);
    }

    if (categoryFilter) {
        categoryFilter.addEventListener('change', applyFilters);
    }

    if (priceFilter) {
        priceFilter.addEventListener('change', applyFilters);
    }
}