class PageLoginController {

    #usernameInput;
    #numberInput;
    #submitButton;

    constructor(reference) {
        this.#usernameInput = reference.querySelector('.js-username-input');
        this.#numberInput = reference.querySelector('.js-number-input');
        this.#submitButton = reference.querySelector('.js-enter-btn');

        this.#bindNameInput();
        this.#bindNumberInput();
        this.#bindSubmitButton();
    }

    #login() {
        const username = this.#usernameInput.value.trim();
        if (!username) return;

        const number = this.#numberInput.value.trim();
        if (!number) return;

        if (!this.#isValidPhone(number)) {
            console.error('Numero inválido');
            return;
        }

        sessionStorage.setItem('username', username);
        sessionStorage.setItem('number', number);
        window.location.href = '/chat';
    }

    #bindNameInput() {
        this.#usernameInput.addEventListener('keydown', (event) => {
            if (event.key === 'Enter') this.#login();
        });
    }

    #bindNumberInput() {
        this.#usernameInput.addEventListener('keydown', (event) => {
            if (event.key === 'Enter') this.#login();
        });
    }

    #bindSubmitButton() {
        this.#submitButton.addEventListener('click', () => this.#login());
    }

    #isValidPhone(value) {
        if (!value) return false;
        const digits = value.replace(/\D/g, '');
        return /^\d{11}$/.test(digits);
    }
}

document.addEventListener('DOMContentLoaded', () => {
    new PageLoginController(document.body);
});
