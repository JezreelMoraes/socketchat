import { SocketEventType } from "./SocketEventType.js";
import { SocketEventDataType } from "./SocketEventDataType.js";

class WebSocketController {

  #webSocket;
  #eventListeners = {};

  constructor() {
    this.#webSocket = this.#initWebSocket();
  }

  subscribe(eventType, callback) {
    if (!this.#eventListeners[eventType]) {
      this.#eventListeners[eventType] = [];
    }
    this.#eventListeners[eventType].push(callback);
  }

  unsubscribe(eventType, callback) {
    const callbackList = this.#eventListeners[eventType];
    if (!callbackList) return;

    const index = callbackList.indexOf(callback);
    if (index === -1) return;

    callbackList.splice(index, 1);
  }

  sendMessage(to, message) {
    this.#sendEvent(this.#buildSocketEvent({
      type: SocketEventType.MESSAGE,
      to: to,
      content: message
    }));
  }

  sendFile(to, file) {
    this.#sendEvent(this.#buildSocketEvent({
      type: SocketEventType.FILE,
      to: to,
      content: file
    }));
  }

  doLogin(name) {
    this.#sendEvent(this.#buildSocketEvent({
      type: SocketEventType.LOGIN,
      content: name
    }));
  }

  #initWebSocket() {
    const webSocket = new WebSocket('ws://localhost:8080');
    webSocket.onopen = () => console.log('Conectado!');
    webSocket.onmessage = (event) => this.#processEvent(event);
    webSocket.onclose = () => console.log('Desconectado.');
    webSocket.onerror = (err) => console.error('Erro:', err);
    return webSocket;
  }

  #processEvent(event) {
    const socketEvent = JSON.parse(event.data);
    console.log("Recebendo: ", socketEvent)

    const callbackList = this.#eventListeners[socketEvent.type];
    if (!callbackList) return;

    for (const callback of callbackList) {
      try {
        callback(socketEvent.data);
      } catch (err) {
        console.error(err);
      }
    }
  }

  #buildSocketEvent({ type, to, content }) {
    return {
      type: type,
      data: {
        [SocketEventDataType.TO]: to,
        [SocketEventDataType.CONTENT]: content
      }
    };
  }

  #sendEvent(socketEvent) {
    console.log(socketEvent);
    this.#webSocket.send(JSON.stringify(socketEvent));
  }
}

export const webSocketController = new WebSocketController();
