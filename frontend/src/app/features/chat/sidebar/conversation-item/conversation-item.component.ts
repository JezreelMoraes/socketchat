import { Component, Input, ViewEncapsulation } from '@angular/core';
import { Contact } from '../../../../core/models/contact';

@Component({
    selector: 'app-conversation-item',
    templateUrl: './conversation-item.component.html',
    standalone: true,
    styleUrls: ['./conversation-item.component.scss'],
    encapsulation: ViewEncapsulation.None
})
export class ConversationItemComponent {
    @Input() contact!: Contact;
    @Input() active = false;

    get displayName(): string {
        const name = this.contact.username;

        if (this.contact.isUser) {
            return name.length <= 13 ? `${name} (Você)` : `${name.substring(0, 12)}... (Você)`;
        }

        return name.length <= 30 ? name : `${name.substring(0, 27)}...`;
    }

    get lastMessagePreview(): string {
        const last = this.contact.history.at(-1);
        if (!last) return '';
        return last.content.length <= 30
            ? last.content
            : `${last.content.substring(0, 27)}...`;
    }

    get unreadLabel(): string {
        if (!this.contact.unread) return '';
        return this.contact.unread > 9 ? '9+' : String(this.contact.unread);
    }
}
