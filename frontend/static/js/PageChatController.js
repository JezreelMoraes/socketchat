import { ChatController } from "./ChatController.js";
import { ChatSidebarController } from "./ChatSidebarController.js";
import { webSocketController } from "./WebSocketController.js";
import { SocketEventType } from "./SocketEventType.js";
import { SocketEventDataType } from "./SocketEventDataType.js";

class PageChatController {

  #userName;

  #chatController;
  #sidebarController;

  constructor(reference) {
    this.#userName = this.#retrieveUserNameOrRedirectToLogin();

    this.#chatController = new ChatController(this, reference.querySelector(".js-chat"));
    this.#sidebarController = new ChatSidebarController(this, reference.querySelector(".js-sidebar"));

    this.#sidebarController.addConversation({
      name: "Ana Lima",
      lastMessage: "tá, vou ver aqui. Me manda o resto depois ples",
      active: false,
      online: true,
      unreadCount: 10
    })

    this.#sidebarController.addConversation({
      name: "Matheus Souza",
      lastMessage: "Foda..",
      active: false,
      online: true,
      unreadCount: 5
    });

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
      webSocketController.doLogin(this.#userName)
    })

    webSocketController.subscribe(SocketEventType.MESSAGE, (data) => {
      this.#chatController.addReceivedMessage(data[SocketEventDataType.CONTENT]);
    });
  }
}

document.addEventListener('DOMContentLoaded', () => {
  new PageChatController(document.body);
});