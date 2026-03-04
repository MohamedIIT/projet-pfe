const puppeteer = require('puppeteer');

(async () => {
    try {
        const browser = await puppeteer.launch({ headless: 'new' });
        const page = await browser.newPage();
        page.on('console', msg => console.log('PAGE LOG:', msg.text()));
        page.on('pageerror', error => console.log('PAGE ERROR:', error.message));
        page.on('response', response => console.log('HTTP:', response.status(), response.url()));

        await page.goto('http://localhost:4200');
        console.log('Navigated, waiting 3s...');
        await new Promise(resolve => setTimeout(resolve, 3000));

        const content = await page.content();
        console.log('--- HTML ---');
        console.log(content.substring(0, 5000));
        console.log('------------');

        await browser.close();
    } catch (err) {
        console.error('SCRIPT ERROR:', err);
    }
})();
