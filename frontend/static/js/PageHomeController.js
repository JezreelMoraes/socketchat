class PageHomeController {

    #nameInput;
    #submitButton;

    constructor(reference) {
        this.#nameInput = reference.querySelector('.js-name-input');
        this.#submitButton = reference.querySelector('.js-enter-btn');

        this.#init();
    }

    #init() {
        this.#bindNameInput();
        this.#bindSubmitButton();
    }

    #login() {
        const name = this.#nameInput.value.trim();
        if (!name) return;

        sessionStorage.setItem('username', name);
        window.location.href = '/chat';
    }

    #bindNameInput() {
        this.#nameInput.addEventListener('keydown', (event) => {
            if (event.key === 'Enter') this.#login();
        });
    }

    #bindSubmitButton() {
        this.#submitButton.addEventListener('click', () => this.#login());
    }
}

document.addEventListener('DOMContentLoaded', () => {
    new PageHomeController(document.body);
});
