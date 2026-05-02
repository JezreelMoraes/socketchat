import { Conversation } from './Conversation.js';

export class Contact {

    id;
    number;
    name;
    avatar;
    active;
    online;
    history;
    unread;
    conversation;

    isUser;

    onActive;

    constructor({ id, number, name, online, history, unread, active, isUser }) {
        this.id = id;
        this.number = number;
        this.name = name;
        this.avatar = this.#buildAvatar(name);
        this.online = online;
        this.history = history || [];
        this.unread = unread || 0;
        this.active = active || false;
        this.isUser = isUser || false;

        this.conversation = new Conversation(this);
    }

    updateActive(active) {
        this.conversation.updateActive(active);
        this.active = active;

        if (active) {
            this.updateUnread(0);
            if (this.onActive) this.onActive();
        }
    };

    updateOnline(online) {
        this.online = online;
        this.conversation.updateOnline(online);
    };

    incrementUnread() {
        this.updateUnread(this.unread + 1);
    };

    updateUnread(count) {
        this.unread = count;
        this.conversation.updateUnread(count);
    };

    addMessage(chatMessage) {
        this.history.push(chatMessage);
        this.conversation.updatePreview(chatMessage);

        if (!this.active) this.incrementUnread();
    };

    getLastMessage() {
        return this.history.at(-1);
    }

    #buildAvatar(name) {
        if (!name) return ':C';
        return name.split(' ').map(i => i[0].toUpperCase()).join('');
    };
}
