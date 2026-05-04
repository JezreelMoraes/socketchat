import { ChatMessage } from './ChatMessage.js';
import { MessageEvent } from './MessageEvent.js';

export class ChatController {

    #user;

    #chat;
    #chatName;
    #chatAvatar;
    #chatStatus;
    #chatHistory;
    #chatInput;
    #chatSubmitButton;
    #chatDropZone;
    #chatDropOverlay;

    #emptyState;

    #activeContact;

    onSendMessage;

    constructor(user, reference) {
        this.#user = user;

        this.#chat = reference.querySelector('.js-conversation');
        this.#emptyState = reference.querySelector('.js-empty-state');

        this.#chatName = reference.querySelector('.js-topbar-name');
        this.#chatAvatar = reference.querySelector('.js-topbar-avatar');
        this.#chatStatus = reference.querySelector('.js-topbar-status');

        this.#chatHistory = reference.querySelector('.js-messages');
        this.#chatInput = reference.querySelector('.js-chat-input');
        this.#chatSubmitButton = reference.querySelector('.js-message-submit');
        this.#chatDropZone = reference.querySelector('.js-drop-zone');
        this.#chatDropOverlay = reference.querySelector('.js-drop-overlay');

        this.#bindChatInput();
        this.#bindSubmitButton();
        this.#bindDragAndDrop();
        this.#bindCloseConversation();
    }

    openConversation(contact) {
        this.#chatName.innerText = contact.name;
        this.#chatAvatar.innerText = contact.avatar;
        this.#updateChatStatus(contact.online);
        this.#loadConversation(contact);
    }

    addReceivedMessage(contact, messageEvent) {
        const chatMessage = new ChatMessage({ type: 'received', messageEvent });
        contact.addMessage(chatMessage);

        if (contact.number === this.#activeContact?.number) {
            this.#addMessage(chatMessage);
        }
    }

    #loadConversation(contact) {
        this.#activeContact = contact;
        this.#chatHistory.innerHTML = '';

        contact.history.forEach((chatMessage) => {
            this.#addMessage(chatMessage);
        });

        this.#showConversation();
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
        this.#chatSubmitButton.addEventListener('click', () => this.#submitMessage());
    }

    #bindDragAndDrop() {
        this.#chatDropZone.addEventListener('dragover', (event) => {
            event.preventDefault();
            this.#chatDropOverlay.classList.add('active');
        });

        this.#chatDropZone.addEventListener('dragleave', (event) => {
            if (!this.#chatDropZone.contains(event.relatedTarget)) {
                this.#chatDropOverlay.classList.remove('active');
            }
        });

        this.#chatDropZone.addEventListener('drop', (event) => {
            event.preventDefault();
            this.#chatDropOverlay.classList.remove('active');
            Array.from(event.dataTransfer.files).forEach(file => this.#sendFile(file));
        });
    }

    #bindCloseConversation() {
        document.addEventListener('keydown', (event) => {
            if (event.key === 'Escape') this.#showEmptyState();
        });
    }

    #submitMessage() {
        const message = this.#chatInput.value.trim();
        if (!message) return;

        this.#chatInput.value = '';
        this.#chatInput.style.height = 'auto';

        const messageEvent = new MessageEvent({
            fromNumber: this.#user.number,
            toNumber: this.#activeContact.number,
            content: message,
            date: new Date(),
            read: false,
        });

        this.#addSentMessage(messageEvent);

        if (this.onSendMessage) {
            this.onSendMessage(messageEvent);
        }
    }

    #sendFile(file) {
        console.log('arquivo para enviar:', file.name, file.type, file.size);
    }

    #addSentMessage(messageEvent) {
        const chatMessage = new ChatMessage({ type: 'sent', messageEvent });

        this.#activeContact.addMessage(chatMessage);
        this.#addMessage(chatMessage);
    }

    #addMessage(chatMessage) {
        const group = document.createElement('div');
        group.className = `msg-group ${ chatMessage.type }`;

        const bubble = document.createElement('div');
        bubble.className = 'bubble';
        bubble.innerText = chatMessage.content;

        group.appendChild(bubble);
        this.#chatHistory.appendChild(group);
        this.#chatHistory.scrollTop = this.#chatHistory.scrollHeight;
    }

    #updateChatStatus(online) {
        this.#chatStatus.innerText = online ? 'online' : 'offline';

        if (online) {
            this.#chatStatus.classList.remove('offline');
        } else {
            this.#chatStatus.classList.add('offline');
        }
    }
}
