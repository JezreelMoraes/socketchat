import { webSocketController } from './WebSocketController.js';
import { SocketEventType } from './SocketEventType.js';
import { SocketEventDataType } from "./SocketEventDataType.js";
import { getUrlParam } from "./UrlUtils.js";

class ChatController {

  #messages;
  #chatInput;
  #submitButton;
  #dropZone;
  #dropOverlay;

  constructor(reference) {
    this.#messages = reference.querySelector('.js-messages');
    this.#chatInput = reference.querySelector('.js-chat-input');
    this.#submitButton = reference.querySelector('.js-message-submit');
    this.#dropZone = reference.querySelector('.js-drop-zone');
    this.#dropOverlay = reference.querySelector('.js-drop-overlay');

    this.#init();
  }

  #init() {
    this.#bindChatInput();
    this.#bindSubmitButton();
    this.#bindDragAndDrop();
    this.#bindWebSocketEvents();
  }

  #bindChatInput() {
    this.#chatInput.addEventListener('keydown', (event) => {
      if (event.ctrlKey && event.key === 'Enter') {
        this.#submitMessage();
      }
    });

    this.#chatInput.addEventListener('input', () => {
      this.#chatInput.style.height = 'auto';
      this.#chatInput.style.height = this.#chatInput.scrollHeight + 'px';
    });
  }

  #bindSubmitButton() {
    this.#submitButton.addEventListener('click', () => this.#submitMessage());
  }

  #bindDragAndDrop() {
    this.#dropZone.addEventListener('dragover', (e) => {
      e.preventDefault();
      this.#dropOverlay.classList.add('active');
    });

    this.#dropZone.addEventListener('dragleave', (e) => {
      if (!this.#dropZone.contains(e.relatedTarget)) {
        this.#dropOverlay.classList.remove('active');
      }
    });

    this.#dropZone.addEventListener('drop', (e) => {
      e.preventDefault();
      this.#dropOverlay.classList.remove('active');
      Array.from(e.dataTransfer.files).forEach(file => this.#sendFile(file));
    });
  }

  #bindWebSocketEvents() {
    const name = getUrlParam('name');

    if (!name) {
      console.error("Nome não informado");
      return;
    }

    webSocketController.addAfterConnectCallback(() => {
      webSocketController.doLogin(name)
    })

    webSocketController.subscribe(SocketEventType.MESSAGE, (data) => {
      this.#addReceivedMessage(data[SocketEventDataType.CONTENT]);
    });
  }

  #submitMessage() {
    const message = this.#chatInput.value.trim();
    if (!message) return;

    this.#addSentMessage(message);
    this.#chatInput.value = '';
    this.#chatInput.style.height = 'auto';

    const to = getUrlParam('to');
    webSocketController.sendMessage(to, message);
  }

  #sendFile(file) {
    console.log('arquivo para enviar:', file.name, file.type, file.size);
    // webSocketController.sendFile(file);
  }

  #addSentMessage(message) {
    this.#addMessage('sent', message);
  }

  #addReceivedMessage(message) {
    this.#addMessage('received', message);
  }

  #addMessage(type, message) {
    const group = document.createElement('div');
    group.className = `msg-group ${ type }`;

    const bubble = document.createElement('div');
    bubble.className = 'bubble';
    bubble.innerText = message;

    group.appendChild(bubble);
    this.#messages.appendChild(group);
    this.#messages.scrollTop = this.#messages.scrollHeight;
  }

}

document.addEventListener('DOMContentLoaded', () => {
  new ChatController(document.body);
});