export class MessageEvent {

    fromNumber;
    toNumber;
    content;
    date;
    read;
    direction;

    constructor({ fromNumber, toNumber, content, date, read, direction }) {
        this.fromNumber = fromNumber;
        this.toNumber = toNumber;
        this.content = content;
        this.date = date;
        this.read = read;
        this.direction = direction;
    }
}
