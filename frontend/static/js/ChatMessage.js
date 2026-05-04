import { MessageDirection } from './MessageDirection.js';

export class ChatMessage {

    type;
    from;
    content;
    date;

    constructor(messageEvent) {
        this.type = messageEvent.direction === MessageDirection.RECEIVED ? 'received' : 'sent';
        this.from = messageEvent.fromNumber;
        this.content = messageEvent.content;
        this.date = messageEvent.date || new Date().toISOString().slice(0, 19);

        Object.freeze(this);
    }

}
