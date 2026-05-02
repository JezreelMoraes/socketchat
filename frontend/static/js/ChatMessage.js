export class ChatMessage {

    type;
    from;
    content;
    date;

    constructor({ type, from, content, date }) {
        this.type = type;
        this.from = from;
        this.content = content;
        this.date = date || new Date();

        Object.freeze(this);
    }

}
