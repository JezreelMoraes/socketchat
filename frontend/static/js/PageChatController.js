import { ChatController } from './ChatController.js';
import { ChatSidebarController } from './ChatSidebarController.js';
import { webSocketController } from './WebSocketController.js';
import { SocketEventType } from './SocketEventType.js';
import { SocketEventDataType } from './SocketEventDataType.js';
import { Contact } from './Contact.js';

class PageChatController {

    #user;
    #contacts = new Map();

    #chatController;
    #sidebarController;

    constructor(reference) {
        this.#chatController = new ChatController(reference.querySelector('.js-chat'));
        this.#sidebarController = new ChatSidebarController(reference.querySelector('.js-sidebar'));

        this.#retrieveUserOrRedirectToLogin();

        this.#bindSidebarEvents();
        this.#bindChatEvents();
        this.#startWetSocket();
    }

    #retrieveUserOrRedirectToLogin() {
        const username = sessionStorage.getItem('username');
        if (!username) return window.location.href = '/';

        this.#user = this.#createContact(username, true);
    };

    #bindSidebarEvents() {
        this.#sidebarController.onSelectConversation = (contact) => {
            this.#chatController.openConversation(contact);
        };
    };

    #bindChatEvents() {
        this.#chatController.onSendMessage = ((contact, message) => {
            webSocketController.sendMessage(contact.name, message);
        });
    };

    #startWetSocket() {
        webSocketController.subscribe(SocketEventType.MESSAGE, (data) => {
            const message = data[SocketEventDataType.CONTENT];
            const from = data[SocketEventDataType.FROM];
            const contact = this.#getContact(from);

            this.#chatController.addReceivedMessage(contact, message);
        });

        webSocketController.subscribe(SocketEventType.CLIENT_ON, (data) => {
            const name = data[SocketEventDataType.CONTENT];
            const contact = this.#getContact(name) || this.#createContact(name);

            contact.updateOnline(true);
        });

        webSocketController.subscribe(SocketEventType.CLIENT_OFF, (data) => {
            const name = data[SocketEventDataType.CONTENT];
            const contact = this.#getContact(name);

            contact.updateOnline(false);
        });

        webSocketController.addAfterConnectCallback(() => {
            webSocketController.doLogin(this.#user.name);
        });

        webSocketController.initWebSocket();
    }

    #getContact(name) {
        return this.#contacts[name];
    }

    #createContact(name, isUser) {
        const contact = new Contact({ name, online: true, isUser });

        this.#contacts[name] = contact;
        this.#sidebarController.addContact(contact);

        return contact;
    }
}

document.addEventListener('DOMContentLoaded', () => {
    new PageChatController(document.body);
});
