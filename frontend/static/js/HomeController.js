import { webSocketController } from './WebSocketController.js';

class HomeController {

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

    webSocketController.initName(name);
    window.location.href = `/chat?name=${ encodeURIComponent(name) }`;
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
  new HomeController(document.body);
});