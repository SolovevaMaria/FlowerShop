let currentPage = 1;
const itemsPerPage = 10;
let totalItems = 0;
let totalPages = 1;
let currentEndpoint = '';

function detectEndpoint() {
    const path = window.location.pathname;

    if (path.includes('flowers.html') || path === '/bouquets') {
        return '/api/flowers';
    } else if (path.includes('sborkaFlowers.html') || path === '/flowers/sborka') {
        return '/api/flowers';
    } else if (path.includes('sborkaLent.html') || path === '/feed') {
        return '/api/feed';
    } else if (path.includes('sborkaPackage.html') || path === '/papers') {
        return '/api/papers';
    } else if (path.includes('bouquets') || path === '/bouquets') {
        return '/api/bouquets'; // ДОБАВЬТЕ ЭТУ СТРОКУ
    } else {
        return '/api/bouquets'; // по умолчанию
    }
}

function initPagination() {
    currentEndpoint = detectEndpoint();

    fetch(`${currentEndpoint}/count`)
        .then(response => response.json())
        .then(totalItemsCount => {
            totalItems = totalItemsCount;
            totalPages = Math.ceil(totalItems / itemsPerPage);

            if (totalPages <= 1) {
                document.getElementById('pagination-container').style.display = 'none';
                return;
            }

            updatePagination();
            loadPageData(1);
        })
        .catch(error => {
            console.error('Ошибка инициализации пагинации:', error);
            document.getElementById('pagination-container').style.display = 'none';
        });
}

function updatePagination() {
    const paginationContainer = document.getElementById('pagination-container');
    if (!paginationContainer) return;

    const paginationNumbers = document.getElementById('pagination-numbers');
    const prevBtn = document.getElementById('prev-btn');
    const nextBtn = document.getElementById('next-btn');

    prevBtn.disabled = currentPage === 1;
    nextBtn.disabled = currentPage === totalPages;

    paginationNumbers.innerHTML = '';

    let startPage = Math.max(1, currentPage - 2);
    let endPage = Math.min(totalPages, currentPage + 2);

    if (startPage > 1) {
        addPageNumber(1);
        if (startPage > 2) {
            addEllipsis();
        }
    }

    for (let i = startPage; i <= endPage; i++) {
        addPageNumber(i);
    }

    if (endPage < totalPages) {
        if (endPage < totalPages - 1) {
            addEllipsis();
        }
        addPageNumber(totalPages);
    }
}

function addPageNumber(pageNumber) {
    const paginationNumbers = document.getElementById('pagination-numbers');
    const button = document.createElement('button');
    button.className = `pagination-number ${pageNumber === currentPage ? 'active' : ''}`;
    button.textContent = pageNumber;
    button.onclick = () => changePage(pageNumber);
    paginationNumbers.appendChild(button);
}

function addEllipsis() {
    const paginationNumbers = document.getElementById('pagination-numbers');
    const ellipsis = document.createElement('span');
    ellipsis.className = 'pagination-ellipsis';
    ellipsis.textContent = '...';
    paginationNumbers.appendChild(ellipsis);
}

function changePage(newPage) {
    if (newPage < 1 || newPage > totalPages || newPage === currentPage) {
        return;
    }

    currentPage = newPage;
    loadPageData(currentPage);
    updatePagination();
    window.scrollTo({ top: 0, behavior: 'smooth' });
}

function loadPageData(page) {
    console.log(`Загрузка страницы ${page} из ${currentEndpoint}`);

    fetch(`${currentEndpoint}?page=${page - 1}&size=${itemsPerPage}`)
        .then(response => response.json())
        .then(data => {
            updateProductsDisplay(data.content);
            // Обновляем totalItems на случай изменения данных
            totalItems = data.totalElements;
            totalPages = Math.ceil(totalItems / itemsPerPage);
        })
        .catch(error => {
            console.error('Ошибка загрузки данных:', error);
        });
}

function updateProductsDisplay(products) {
    const productsContainer = document.querySelector('.products-grid, .flowers-carousel-track');
    if (!productsContainer) return;

    const productType = currentEndpoint.includes('flowers') ? 'FLOWER' :
        currentEndpoint.includes('feed') ? 'FEED' :
            currentEndpoint.includes('papers') ? 'PAPER' : 'BOUQUET';

    productsContainer.innerHTML = products.map(product => {
        const name = product.flower || product.feed || product.paper || product.bouquetName || 'Товар';
        const description = product.description || product.descriptionBouquet || 'Описание товара';
        const price = product.price || 0;
        const photo = product.photo || '';
        const id = product.id;

        return `
            <div class="product-card" data-id="${id}" data-type="${productType}">
                <div class="product-image">
                    ${photo ? `
                        <img src="data:image/jpeg;base64,${photo}" 
                             alt="${name}"
                             style="width: 100%; height: 250px; object-fit: cover;">
                    ` : `
                        <div class="no-image" style="height: 250px; display: flex; align-items: center; justify-content: center; background: #f5f5f5;">
                            [Фото товара]
                        </div>
                    `}
                </div>
                <div class="product-info">
                    <h3 class="product-title">${name}</h3>
                    <p class="product-description">${description}</p>
                    <div class="product-price">₽${price}</div>
                    <button class="btn add-to-cart"
                            data-product="${name}"
                            data-price="${price}"
                            data-id="${id}"
                            data-type="${productType}">
                        В корзину
                    </button>
                </div>
            </div>
        `;
    }).join('');

    initCart();
}