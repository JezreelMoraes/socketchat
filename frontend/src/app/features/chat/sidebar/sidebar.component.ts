import { Component, EventEmitter, Input, Output, ViewEncapsulation } from '@angular/core';
import { Contact } from '../../../core/models/contact';
import { ConversationItemComponent } from './conversation-item/conversation-item.component';
import { FormsModule } from '@angular/forms';
import { CommonModule} from '@angular/common';

@Component({
    selector: 'app-sidebar',
    templateUrl: './sidebar.component.html',
    imports: [
        ConversationItemComponent,
        FormsModule,
        CommonModule
    ],
    standalone: true,
    styleUrls: ['./sidebar.component.scss']
    // encapsulation: ViewEncapsulation.None
})
export class SidebarComponent {
    @Input() contacts: Contact[] = [];
    @Input() activeContact: Contact | null = null;
    @Output() contactSelected = new EventEmitter<Contact>();

    searchTerm = '';

    filteredContacts(): Contact[] {
        if (!this.searchTerm.trim()) return this.contacts;
        const term = this.searchTerm.toLowerCase();
        return this.contacts.filter(c =>
            c.username.toLowerCase().includes(term)
        );
    }
}
