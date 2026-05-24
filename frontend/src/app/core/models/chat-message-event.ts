import { MessageDirection } from '../enums/mesage-direction.enum';

export interface ChatMessageEvent {
    fromNumber: string;
    toNumber: string;
    content: string;
    date: string;
    read: boolean;
    direction: MessageDirection;
}
