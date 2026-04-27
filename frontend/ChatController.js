function ChatController(reference) {

  const _this = this

  const chat = reference.querySelector(".chat");
  const chatInput = reference.querySelector(".js-chat-input");
  const submitButton = reference.querySelector(".js-message-submit");
  const webSocket = buildWebSocket();

  function init() {
    bindChatInput();
    bindSubmitButton();
  };

  function buildWebSocket(params) {
    const webSocket = new WebSocket('ws://localhost:8080');
    webSocket.onopen = () => console.log('Conectado!');
    webSocket.onmessage = (event) => addOtherMessage(event.data);
    webSocket.onclose = () => console.log('Desconectado.');
    webSocket.onerror = (err) => console.error('Erro:', err);

    return webSocket;
  }

  function bindChatInput() {
    chatInput.addEventListener("keydown", (event) => {
      if (event.ctrlKey && event.key === 'Enter') {
        submitMessage();
      }
    })
  };

  function bindSubmitButton(params) {
    submitButton.addEventListener("click", submitMessage)
  };

  function submitMessage() {
    if (!chatInput.innerText) return;

    const message = chatInput.innerText.trim()
    addOwnerMessage(message);
    chatInput.innerText = "";

    webSocket.send(message);
  };

  function createDiv(className) {
    const element = document.createElement('div');
    element.className = `${className}`;
    return element;
  }

  function createOwnerContainer() {
    return createDiv("owner");
  }

  function createOtherContainer() {
    return createDiv("other");
  }

  function addOwnerMessage(message) {
    addMessage(createOwnerContainer(), message);
  }

  function addOtherMessage(message) {
    addMessage(createOtherContainer(), message);
  }

  function addMessage(ownerContainer, message) {
    const messageContainer = document.createElement('div');
    messageContainer.className = 'message';
    messageContainer.innerText = message;

    ownerContainer.appendChild(messageContainer)
    chat.appendChild(ownerContainer);
  }

  init();
}

let chatController;
document.addEventListener("DOMContentLoaded", () => {
  const reference = document.body;
  chatController = new ChatController(reference);
})