import { MessageDirection } from '../enums/mesage-direction.enum';

export interface ChatMessageEvent {
    fromPhoneNumber: string;
    toPhoneNumber: string;
    content: string;
    date: string;
    read: boolean;
    direction: MessageDirection;
}
