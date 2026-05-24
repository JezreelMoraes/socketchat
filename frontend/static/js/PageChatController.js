import { ChatController } from './ChatController.js';
import { ChatSidebarController } from './ChatSidebarController.js';
import { webSocketController } from './WebSocketController.js';
import { SocketEventType } from './SocketEventType.js';
import { Contact } from './Contact.js';
import { UserLogin } from './UserLogin.js';

class PageChatController {

    #user;
    #contacts = new Map();

    #chatController;
    #sidebarController;

    constructor(reference) {
        this.#sidebarController = new ChatSidebarController(reference.querySelector('.js-sidebar'));
        this.#bindSidebarEvents();

        this.#retrieveUserOrRedirectToLogin().then(() => {
            this.#chatController = new ChatController(this.#user, reference.querySelector('.js-chat'));
            this.#bindChatEvents();

            this.#startWetSocket();
        });
    }

    async #retrieveUserOrRedirectToLogin() {
        const username = sessionStorage.getItem('username');
        const number = sessionStorage.getItem('number');

        if (!username || !number) {
            window.location.href = '/';
            await this.#sleep(1000);
            return;
        };

        this.#user = this.#createContact(new UserLogin({ username, number }), true);
    };

    #bindSidebarEvents() {
        this.#sidebarController.onSelectConversation = (contact) => {
            this.#chatController.openConversation(contact);
        };
    };

    #bindChatEvents() {
        this.#chatController.onSendMessage = ((messageEvent) => {
            webSocketController.sendMessage(messageEvent);
        });
    };

    #startWetSocket() {
        webSocketController.subscribe(SocketEventType.SEND_MESSAGE, (messageEvent) => {
            const contactNumber = messageEvent.fromNumber === this.#user.number
                ? messageEvent.toNumber
                : messageEvent.fromNumber

            const contact = this.#getContact(contactNumber);
            this.#chatController.addChatMessage(contact, messageEvent);
        });

        webSocketController.subscribe(SocketEventType.CONTACT_ON, (userLogin) => {
            this.#getOrCreateContact(userLogin).updateOnline(true);
        });

        webSocketController.subscribe(SocketEventType.CONTACT_OFF, (userLogin) => {
            this.#getOrCreateContact(userLogin).updateOnline(false);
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
