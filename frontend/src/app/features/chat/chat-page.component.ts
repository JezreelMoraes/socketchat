import { Component, OnInit, signal, ViewEncapsulation } from '@angular/core';
import { WebsocketService } from '../../core/services/websocket.service';
import { AuthService } from '../../core/services/auth.service';
import { Contact } from '../../core/models/contact';
import { ChatMessageEvent } from '../../core/models/chat-message-event';
import { SocketEventType } from '../../core/enums/socket-event.enum';
import { ChatMessage } from '../../core/models/chat-message';
import { UserLogin } from '../../core/models/user-login';
import { SidebarComponent } from './sidebar/sidebar.component';
import { ConversationComponent } from './conversation/conversation.component';
import { CommonModule } from '@angular/common';

@Component({
    selector: 'app-chat',
    imports: [
        SidebarComponent,
        ConversationComponent,
        CommonModule
    ],
    templateUrl: './chat-page.component.html',
    styleUrl: './chat-page.component.scss',
    standalone: true
})
export class ChatPageComponent implements OnInit {
    contacts = new Map<string, Contact>();
    contactList = signal<Contact[]>([]);          // ← signal, não array simples
    activeContact = signal<Contact | null>(null);
    user!: Contact;

    constructor(
        private ws: WebsocketService,
        private auth: AuthService
    ) {
    }

    ngOnInit() {
        this.user = this.auth.currentUser();

        this.ws.on<ChatMessageEvent>(SocketEventType.SEND_MESSAGE, (msg) => {
            const number = msg.fromNumber === this.user.number
                ? msg.toNumber
                : msg.fromNumber;

            const contact = this.getOrCreate(number);
            contact.addMessage(new ChatMessage(msg));
            this.contactList.update(list => [...list]); // força rerender das mensagens
        });

        this.ws.on<UserLogin>(SocketEventType.CONTACT_ON, (u) => {
            this.getOrCreate(u.number).online = true;
            this.contactList.update(list => [...list]);
        });

        this.ws.on<UserLogin>(SocketEventType.CONTACT_OFF, (u) => {
            this.getOrCreate(u.number).online = false;
            this.contactList.update(list => [...list]);
        });

        this.ws.on('AFTER_CONNECT', () =>
            this.ws.send(SocketEventType.LOGIN, this.user)
        );

        this.ws.connect();
    }

    openConversation(contact: Contact) {
        if (this.activeContact()) {
            this.activeContact()!.active = false;
        }
        contact.active = true;
        contact.clearUnread();
        this.activeContact.set(contact);
    }

    sendMessage(event: ChatMessageEvent) {
        const msg = new ChatMessage(event);
        this.activeContact()!.addMessage(msg);
        this.ws.send(SocketEventType.SEND_MESSAGE, event);
        this.contactList.update(list => [...list]);
    }

    private getOrCreate(number: string): Contact {
        if (this.contacts.has(number)) {
            return this.contacts.get(number)!;
        }

        const contact = new Contact({ number, username: number });
        this.contacts.set(number, contact);
        this.contactList.update(list => [...list, contact]);
        return contact;
    }
}
