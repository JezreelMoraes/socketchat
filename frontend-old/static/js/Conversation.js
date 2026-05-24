export class Conversation {

    reference;
    avatar;
    username;
    preview;
    unread;

    constructor(contact) {
        this.reference = document.createElement('li');
        this.reference.classList.add('conv-item');
        if (contact.active) this.reference.classList.add('active');
        if (contact.online) this.reference.classList.add('online');

        this.avatar = document.createElement('div');
        this.avatar.classList.add('conv-item__avatar');
        this.avatar.innerText = contact.avatar;

        const info = document.createElement('div');
        info.classList.add('conv-item__info');

        this.username = document.createElement('span');
        this.username.classList.add('conv-item__username');
        this.username.innerText = this.#formatUsername(contact);

        this.preview = document.createElement('span');
        this.preview.classList.add('conv-item__preview');
        this.updatePreview(contact.getLastMessage());

        this.reference.appendChild(this.avatar);
        info.appendChild(this.username);
        info.appendChild(this.preview);
        this.reference.appendChild(info);

        this.unread = document.createElement('span');
        this.unread.classList.add('conv-item__badge');
        this.reference.appendChild(this.unread);
        this.updateUnread(contact.unread);

        this.#bindSelectConversation(contact);
    };

    updateUnread(count) {
        this.unread.innerText = this.#formatUnread(count);
        this.unread.hidden = !count;
    };

    updateActive(active) {
        if (active) {
            this.reference.classList.add('active');
        } else {
            this.reference.classList.remove('active');
        }
    };

    updateOnline(online) {
        if (online) {
            this.reference.classList.add('online');
            this.reference.classList.remove('offline');
        } else {
            this.reference.classList.remove('online');
            this.reference.classList.add('offline');
        }
    };

    updatePreview(chatMessage) {
        this.preview.innerText = this.#formatPreview(chatMessage);
    };

    #formatUsername(contact) {
        const username = contact.username;

        if (contact.isUser) {
            if (username.length <= 13) return username + ' (Você)';
            return username.substring(0, 12) + '... (Você)';
        }

        if (username.length <= 30) return username;
        return username.substring(0, 27) + '...';
    };

    #formatPreview(chatMessage) {
        if (!chatMessage) return '';

        if (chatMessage.content.length <= 30) return chatMessage.content;
        return chatMessage.content.substring(0, 27) + '...';
    };

    #formatUnread(count) {
        if (!count) return '';
        if (count <= 9) return count;
        return '9+';
    };

    #bindSelectConversation(contact) {
        this.reference.addEventListener('click', () => {
            if (!contact.active) contact.updateActive(true);
        });
    };
}
