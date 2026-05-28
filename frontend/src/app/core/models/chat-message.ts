import { MessageDirection } from '../enums/mesage-direction.enum';
import { ChatMessageEvent } from './chat-message-event'

export class ChatMessage {
    readonly type: 'sent' | 'received';
    readonly from: string;
    readonly content: string;
    readonly date: string;

    constructor(event: ChatMessageEvent) {
        this.type = event.direction === MessageDirection.RECEIVED ? 'received' : 'sent';
        this.from = event.fromPhoneNumber;
        this.content = event.content;
        this.date = event.date ?? new Date().toISOString().slice(0, 19);
    }
}
