import { Component, ElementRef, EventEmitter, Input, Output, ViewChild, ViewEncapsulation } from '@angular/core';
import { Contact } from '../../../core/models/contact';
import { MessageDirection } from '../../../core/enums/mesage-direction.enum';
import { ChatMessageEvent } from '../../../core/models/chat-message-event';

@Component({
    selector: 'app-conversation',
    imports: [],
    templateUrl: './conversation.component.html',
    styleUrl: './conversation.component.scss',
    standalone: true,
    encapsulation: ViewEncapsulation.None
})
export class ConversationComponent {
    @Input() contact!: Contact;
    @Input() user!: Contact;
    @Output() messageSent = new EventEmitter<ChatMessageEvent>();

    @ViewChild('messagesContainer') messagesContainer!: ElementRef;

    messageText = '';
    showDropOverlay = false;

    submit() {
        const text = this.messageText.trim();
        if (!text) return;

        this.messageText = '';

        const event: ChatMessageEvent = {
            fromPhoneNumber: this.user.phoneNumber,
            toPhoneNumber: this.contact.phoneNumber,
            content: text,
            direction: MessageDirection.SENT,
            date: new Date().toISOString().slice(0, 19),
            read: false,
        };

        this.messageSent.emit(event);
    }

    autoResize(e: Event) {
        const el = e.target as HTMLTextAreaElement;
        el.style.height = 'auto';
        el.style.height = el.scrollHeight + 'px';
    }

    // scroll automático quando chegam mensagens
    ngAfterViewChecked() {
        const el = this.messagesContainer.nativeElement;
        el.scrollTop = el.scrollHeight;
    }

    onDrop(e: DragEvent) {
        e.preventDefault();
        this.showDropOverlay = false;
        Array.from(e.dataTransfer?.files || []).forEach(f => console.log(f));
    }
}
