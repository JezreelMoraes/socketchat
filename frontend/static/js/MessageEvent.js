export class MessageEvent {

    fromNumber;
    toNumber;
    content;
    date;
    read;

    constructor({ fromNumber, toNumber, content, date, read }) {
        this.fromNumber = fromNumber;
        this.toNumber = toNumber;
        this.content = content;
        this.date = date;
        this.read = read;
    }
}
