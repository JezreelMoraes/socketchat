import { ChatController } from "./ChatController.js";
import { ChatSidebarController } from "./ChatSidebarController.js";
import { webSocketController } from "./WebSocketController.js";
import { SocketEventType } from "./SocketEventType.js";
import { SocketEventDataType } from "./SocketEventDataType.js";

class PageChatController {

    #username;

    #chatController;
    #sidebarController;

    #contacts = new Map();

    constructor(reference) {
        this.#username = this.#retrieveUserNameOrRedirectToLogin();

        this.#chatController = new ChatController(this, reference.querySelector(".js-chat"));
        this.#sidebarController = new ChatSidebarController(this, reference.querySelector(".js-sidebar"));

        this.#sidebarController.addConversationIfNecessary({
            name: this.#username,
            online: true,
        })

        this.#sidebarController.onConversationSelect = (data) => {
            const concatData = Object.assign(data, { online: this.#getContact(data.name).online })
            this.#chatController.openConversation(concatData);
        };

        this.#doLogin();
    }

    #retrieveUserNameOrRedirectToLogin() {
        const username = sessionStorage.getItem("username");
        if (username) return username;
        window.location.href = '/';
    };

    #doLogin() {
        webSocketController.initWebSocket();
        webSocketController.addAfterConnectCallback(() => {
            webSocketController.doLogin(this.#username)
        })

        webSocketController.subscribe(SocketEventType.MESSAGE, (data) => {
            const message = data[SocketEventDataType.CONTENT];
            const from = data[SocketEventDataType.FROM];

            this.#chatController.addReceivedMessage(from, message);
        });

        webSocketController.subscribe(SocketEventType.CLIENT_ON, (data) => {
            const name = data[SocketEventDataType.CONTENT];
            this.#updateContactOnlineStatus(name, true);
            this.#sidebarController.addConversationIfNecessary({ name });
        });

        webSocketController.subscribe(SocketEventType.CLIENT_OFF, (data) => {
            const name = data[SocketEventDataType.CONTENT];
            this.#updateContactOnlineStatus(name, false);
            this.#sidebarController.setConversationOffline(name);
        });
    }

    #updateContactOnlineStatus(name, online) {
        const contact = this.#getContact(name)
        contact.online = online;
    }

    #getContact(name) {
        if (!this.#contacts[name]) {
            this.#contacts[name] = { name, online: true }
        }

        return this.#contacts[name];
    }
}

document.addEventListener('DOMContentLoaded', () => {
    new PageChatController(document.body);
});