import { SocketEventType } from './SocketEventType.js';
import { SocketEventDataType } from './SocketEventDataType.js';

class WebSocketController {

    #webSocket;
    #eventListeners = {};

    initWebSocket() {
        console.log('Conectando...');

        const webSocket = new WebSocket('ws://localhost:8080');
        webSocket.onopen = this.#onConnect;
        webSocket.onmessage = (event) => this.#processEvent(event);
        webSocket.onclose = this.#retryConnectionAfterOneSecond;
        webSocket.onerror = (err) => console.error('Socket Error:', err);

        this.#webSocket = webSocket;
    }

    subscribe(eventType, callback) {
        if (this.#eventListeners[eventType] === undefined) {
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

    doLogin(userLogin) {
        this.#sendEvent(this.#buildSocketEvent({
            type: SocketEventType.LOGIN,
            content: JSON.stringify(userLogin)
        }));
    }

    addAfterConnectCallback(callback) {
        this.subscribe(SocketEventType.AFTER_CONNECT, callback);

        if (this.#webSocket?.readyState === WebSocket.OPEN) {
            this.#executeCallback(callback);
        }
    }

    #retryConnectionAfterOneSecond = () => {
        console.log('Desconectado.');
        setTimeout(() => this.initWebSocket(), 1000);
    };

    #onConnect = () => {
        console.log('Conectado!');
        this.#executeAfterConnectCallbacks();
    };

    #executeAfterConnectCallbacks = () => {
        const callbackList = this.#eventListeners[SocketEventType.AFTER_CONNECT] || [];
        callbackList.forEach((callback) => {
            this.#executeCallback(callback);
        });
    };

    #executeCallback(callback, ...args) {
        try {
            callback(...args);
        } catch (err) {
            console.error(err);
        }
    }

    #processEvent(event) {
        const socketEvent = JSON.parse(event.data);
        console.log('Receiving: ', socketEvent);

        const callbackList = this.#eventListeners[socketEvent.type] || [];
        callbackList.forEach((callback) => {
            this.#executeCallback(callback, socketEvent.data);
        });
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
        console.log('Sending: ', socketEvent);
        this.#webSocket.send(JSON.stringify(socketEvent));
    }
}

export const webSocketController = new WebSocketController();
