import { ChatController } from "./ChatController.js";
import { ChatSidebarController } from "./ChatSidebarController.js";
import { getUrlParam } from "./UrlUtils.js";
import { webSocketController } from "./WebSocketController.js";

class PageChatController {

  #chatController;
  #sidebarController;

  constructor(reference) {
    this.#chatController = new ChatController(reference.querySelector(".js-chat"));
    this.#sidebarController = new ChatSidebarController(reference.querySelector(".js-sidebar"));

    this.#doLogin();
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
      active: true,
      online: true,
      unreadCount: 5
    })
  }

  #doLogin() {
    const name = getUrlParam('name');

    if (!name) {
      console.error("Nome não informado");
      return;
    }

    webSocketController.addAfterConnectCallback(() => {
      webSocketController.doLogin(name)
    })
  }
}

document.addEventListener('DOMContentLoaded', () => {
  new PageChatController(document.body);
});