function initPage() {
    console.log('Page initialized');
}

document.addEventListener('DOMContentLoaded', function() {
    console.log('DOM loaded');
    initPage();
});

window.initPage = initPage;