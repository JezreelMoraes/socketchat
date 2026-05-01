export class ChatSidebarController {

  #sidebar;
  #conversationList;

  constructor(reference) {
    this.#sidebar = reference;
    this.#conversationList = reference.querySelector(".js-conv-list");
  }

  addConversation({ name, lastMessage, active, online, unreadCount }) {
    const conversation = document.createElement('li');
    const classes = ['conv-item']
    if (active) classes.push('active');
    if (online) classes.push('online');

    conversation.className = classes.join(" ");

    const avatar = document.createElement('div');
    avatar.className = 'conv-item__avatar';
    avatar.innerText = name.split(" ").map(i => i[0].toUpperCase()).join("");

    const info = document.createElement('div');
    info.className = 'conv-item__info';

    const infoName = document.createElement('span');
    infoName.className = 'conv-item__name';
    infoName.innerText = name;

    const infoPreview = document.createElement('span');
    infoPreview.className = 'conv-item__preview';
    infoPreview.innerText = this.#formatLastMessagePreview(lastMessage);

    const unread = document.createElement('span');
    unread.className = 'conv-item__badge';
    unread.innerText = this.#formatUnreadCount(unreadCount);

    conversation.appendChild(avatar);
    info.appendChild(infoName);
    info.appendChild(infoPreview);
    conversation.appendChild(info);
    conversation.appendChild(unread);

    this.#conversationList.appendChild(conversation);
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

}