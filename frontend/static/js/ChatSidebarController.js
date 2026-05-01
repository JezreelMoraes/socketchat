export class ChatSidebarController {

  #pageChatController;

  #sidebar;
  #conversationList;
  #currentActiveConversation;

  onConversationSelect;

  constructor(pageChatController, reference) {
    this.#pageChatController = pageChatController;
    this.#sidebar = reference;
    this.#conversationList = reference.querySelector(".js-conv-list");
  }

  addConversation({ name, lastMessage, active, online, unreadCount }) {
    const conversation = document.createElement('li');
    const classes = ['conv-item']
    if (active) classes.push('active');
    if (online) classes.push('online');

    conversation.className = classes.join(" ");

    const avatar = this.#buildAvatar(name)
    const avatarElement = document.createElement('div');
    avatarElement.className = 'conv-item__avatar';
    avatarElement.innerText = avatar;

    const info = document.createElement('div');
    info.className = 'conv-item__info';

    const infoName = document.createElement('span');
    infoName.className = 'conv-item__name';
    infoName.innerText = name;

    const infoPreview = document.createElement('span');
    infoPreview.className = 'conv-item__preview';
    infoPreview.innerText = this.#formatLastMessagePreview(lastMessage);

    conversation.appendChild(avatarElement);
    info.appendChild(infoName);
    info.appendChild(infoPreview);
    conversation.appendChild(info);

    if (unreadCount) {
      const unread = document.createElement('span');
      unread.className = 'conv-item__badge';
      unread.innerText = this.#formatUnreadCount(unreadCount);
      conversation.appendChild(unread);
    }

    this.#bindConversation(conversation, { name, avatar })

    this.#conversationList.appendChild(conversation);
  }

  #buildAvatar(name) {
    return name.split(" ").map(i => i[0].toUpperCase()).join("")
  }

  #formatLastMessagePreview(message) {
    if (!message) return "";
    if (message.length <= 30) return message;
    return message.substring(0, 27) + "...";
  }

  #formatUnreadCount(unreadCount) {
    if (!unreadCount) return "";
    if (unreadCount <= 9) return unreadCount;
    return "9+";
  }

  #bindConversation(conversation, data) {
    conversation.addEventListener('click', () => {
      if (this.#currentActiveConversation) {
        this.#currentActiveConversation.reference.classList.remove('active');
      }

      conversation.classList.add('active');

      this.#currentActiveConversation = {
        reference: conversation,
        data: data
      };

      if (this.onConversationSelect) {
        this.onConversationSelect(data);
      }
    })
  }

}