import { ChatController } from "./ChatController.js";
import { ChatSidebarController } from "./ChatSidebarController.js";
import { webSocketController } from "./WebSocketController.js";
import { SocketEventType } from "./SocketEventType.js";
import { SocketEventDataType } from "./SocketEventDataType.js";

class PageChatController {

  #username;

  #chatController;
  #sidebarController;

  constructor(reference) {
    this.#username = this.#retrieveUserNameOrRedirectToLogin();

    this.#chatController = new ChatController(this, reference.querySelector(".js-chat"));
    this.#sidebarController = new ChatSidebarController(this, reference.querySelector(".js-sidebar"));

    this.#sidebarController.addConversation({
      name: this.#username,
      online: true,
    })

    this.#sidebarController.onConversationSelect = (data) => {
      this.#chatController.openConversation(data);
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

      this.#sidebarController.addConversation({
        name: name,
        online: true,
      });
    });
  }
}

document.addEventListener('DOMContentLoaded', () => {
  new PageChatController(document.body);
});