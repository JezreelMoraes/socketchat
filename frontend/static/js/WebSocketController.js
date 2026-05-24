import { SocketEventType } from './SocketEventType.js';

class WebSocketController {

    #webSocket;
    #eventListeners = {};

    initWebSocket() {
        console.log('Connecting...');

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

    sendMessage(messageEvent) {
        this.#sendEvent({
            type: SocketEventType.SEND_MESSAGE,
            data: messageEvent
        });
    }

    sendFile(to, file) {
        this.#sendEvent({
            type: SocketEventType.UPLOAD_FILE,
            data: { to, file }
        });
    }

    doLogin(userLogin) {
        this.#sendEvent({
            type: SocketEventType.LOGIN,
            data: userLogin
        });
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

    #sendEvent(socketEvent) {
        console.log('Sending: ', socketEvent);
        this.#webSocket.send(JSON.stringify(socketEvent));
    }
}

export const webSocketController = new WebSocketController();
