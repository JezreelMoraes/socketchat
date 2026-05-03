import { ChatController } from './ChatController.js';
import { ChatSidebarController } from './ChatSidebarController.js';
import { webSocketController } from './WebSocketController.js';
import { SocketEventType } from './SocketEventType.js';
import { SocketEventDataType } from './SocketEventDataType.js';
import { Contact } from './Contact.js';
import { UserLogin } from './UserLogin.js';

class PageChatController {

    #user;
    #contacts = new Map();

    #chatController;
    #sidebarController;

    constructor(reference) {
        this.#chatController = new ChatController(reference.querySelector('.js-chat'));
        this.#sidebarController = new ChatSidebarController(reference.querySelector('.js-sidebar'));

        this.#bindSidebarEvents();
        this.#bindChatEvents();

        this.#retrieveUserOrRedirectToLogin().then(() => {
            this.#startWetSocket();
        });
    }

    async #retrieveUserOrRedirectToLogin() {
        const name = sessionStorage.getItem('username');
        const number = sessionStorage.getItem('number');

        if (!name || !number) {
            window.location.href = '/';
            await this.#sleep(1000);
            return;
        };

        this.#user = this.#createContact(new UserLogin({ name, number }), true);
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
            const userLogin = data[SocketEventDataType.CONTENT];
            const contact = this.#getOrCreateContact(userLogin);

            contact.updateOnline(true);
        });

        webSocketController.subscribe(SocketEventType.CLIENT_OFF, (data) => {
            const userLogin = data[SocketEventDataType.CONTENT];
            const contact = this.#getOrCreateContact(userLogin);

            contact.updateOnline(false);
        });

        webSocketController.addAfterConnectCallback(() => {
            webSocketController.doLogin(new UserLogin({ ...this.#user }));
        });

        webSocketController.initWebSocket();
    }

    #getOrCreateContact(userLogin) {
        return this.#getContact(userLogin.number) || this.#createContact(userLogin);
    }

    #getContact(number) {
        return this.#contacts[number];
    }

    #createContact(userLogin, isUser) {
        const contact = new Contact({
            ...userLogin, isUser
        });

        this.#contacts[userLogin.number] = contact;
        this.#sidebarController.addContact(contact);

        return contact;
    }

    #sleep(ms) {
        return new Promise(resolve => setTimeout(resolve, ms));
    }
}

document.addEventListener('DOMContentLoaded', () => {
    new PageChatController(document.body);
});
