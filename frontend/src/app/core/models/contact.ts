import { ChatMessage } from './chat-message';

export class Contact {
    id?: string;
    phoneNumber: string;
    username: string;
    avatar: string;
    online = true;
    active = false;
    unread = 0;
    isUser: boolean;
    history: ChatMessage[] = [];
    displayName?: string;
    lastMessagePreview?: string;

    constructor(data: { id?: string; phoneNumber: string; username: string; isUser?: boolean; history?: ChatMessage[]; unread?: number }) {
        this.id = data.id;
        this.phoneNumber = data.phoneNumber;
        this.username = data.username;
        this.avatar = this.buildAvatar(data.username);
        this.isUser = data.isUser ?? false;
        this.history = data.history ?? [];
        this.unread = data.unread ?? 0;
    }

    addMessage(message: ChatMessage) {
        this.history.push(message);
        if (!this.active) this.unread++;
    }

    clearUnread() {
        this.unread = 0;
    }

    getLastMessage(): ChatMessage | undefined {
        return this.history.at(-1);
    }

    private buildAvatar(username: string): string {
        if (!username) return ':C';
        return username.split(' ').map(w => w[0].toUpperCase()).join('');
    }
}
