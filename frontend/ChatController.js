function ChatController(reference) {

  const _this = this

  const chat = reference.querySelector(".chat");
  const chatInput = reference.querySelector(".js-chat-input");
  const submitButton = reference.querySelector(".js-message-submit");

  function init() {
    bindChatInput();
    bindSubmitButton();
  };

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

    addOwnerMessage(chatInput.innerText.trim());

    chatInput.innerText = "";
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