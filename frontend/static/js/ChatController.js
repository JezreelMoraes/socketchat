import { webSocketController } from './WebSocketController.js';

export class ChatController {

    #pageChatController;

    #chatName;
    #chatAvatar;
    #chatStatus;

    #chat
    #emptyState

    #messages;
    #chatInput;
    #submitButton;
    #dropZone;
    #dropOverlay;

    #currentConversation;
    #conversationsHistory = new Map();

    constructor(pageChatController, reference) {
        this.#pageChatController = pageChatController

        this.#chat = reference.querySelector(".js-conversation");
        this.#emptyState = reference.querySelector(".js-empty-state");

        this.#chatName = reference.querySelector('.js-topbar-name');
        this.#chatAvatar = reference.querySelector('.js-topbar-avatar');
        this.#chatStatus = reference.querySelector('.js-topbar-status');

        this.#messages = reference.querySelector('.js-messages');
        this.#submitButton = reference.querySelector('.js-message-submit');
        this.#dropZone = reference.querySelector('.js-drop-zone');
        this.#dropOverlay = reference.querySelector('.js-drop-overlay');
        this.#chatInput = reference.querySelector('.js-chat-input');

        this.#bindChatInput();
        this.#bindSubmitButton();
        this.#bindDragAndDrop();

        this.#bindCloseConversation();
    }

    openConversation({ name, avatar, online }) {
        this.#chatName.innerText = name;
        this.#chatAvatar.innerText = avatar;
        this.#chatStatus.innerText = online ? 'online' : 'offline'

        this.#currentConversation = { name, avatar }

        this.#loadConversation(name);
        this.#showConversation();
    }

    addReceivedMessage(from, message) {
        this.#addMessageToHistory(from, 'received', message);

        if (from === this.#currentConversation.name) {
            this.#addMessage('received', message);
        }
    }

    #getConversationHistory(name) {
        if (!this.#conversationsHistory[name]) {
            this.#conversationsHistory[name] = [];
        }

        return this.#conversationsHistory[name];
    }

    #loadConversation(name) {
        const history = this.#getConversationHistory(name);

        this.#messages.innerHTML = "";
        history.forEach((sentMessage) => {
            this.#addMessage(sentMessage.type, sentMessage.message);
        })
    }

    #showConversation() {
        this.#emptyState.hidden = true;
        this.#chat.hidden = false;
    }

    #showEmptyState() {
        this.#emptyState.hidden = false;
        this.#chat.hidden = true;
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

    #bindCloseConversation() {
        document.addEventListener('keydown', (event) => {
            if (event.key === 'Escape') this.#showEmptyState();
        })
    }

    #submitMessage() {
        const message = this.#chatInput.value.trim();
        if (!message) return;

        this.#addSentMessage(message);
        this.#chatInput.value = '';
        this.#chatInput.style.height = 'auto';

        webSocketController.sendMessage(this.#currentConversation.name, message);
    }

    #sendFile(file) {
        console.log('arquivo para enviar:', file.name, file.type, file.size);
    }

    #addSentMessage(message) {
        this.#addMessageToHistory(this.#currentConversation.name, 'sent', message);
        this.#addMessage('sent', message);
    }

    #addMessageToHistory(name, type, message) {
        this.#getConversationHistory(name).push({ type, message })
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
