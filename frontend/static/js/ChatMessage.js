export class ChatMessage {

    type;
    from;
    content;
    date;

    constructor({ type, messageEvent }) {
        this.type = type;
        this.from = messageEvent.fromNumber;
        this.content = messageEvent.content;
        this.date = messageEvent.date || new Date();

        Object.freeze(this);
    }

}
