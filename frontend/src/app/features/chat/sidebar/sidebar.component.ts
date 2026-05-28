import { Component, EventEmitter, Input, Output } from '@angular/core';
import { Contact } from '../../../core/models/contact';
import { ConversationItemComponent } from './conversation-item/conversation-item.component';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { AddContactModalComponent } from './add-contact/add-contact-modal.component'
import { ContactData } from '../../../core/models/contact-data';

@Component({
    selector: 'app-sidebar',
    templateUrl: './sidebar.component.html',
    imports: [
        ConversationItemComponent,
        FormsModule,
        CommonModule,
        AddContactModalComponent
    ],
    standalone: true,
    styleUrls: ['./sidebar.component.scss']
})
export class SidebarComponent {
    @Input() contacts: Contact[] = [];
    @Input() activeContact: Contact | null = null;
    @Output() contactSelected = new EventEmitter<Contact>();
    @Output() addContact = new EventEmitter<ContactData>();

    searchTerm = '';
    showModal = false;

    filteredContacts(): Contact[] {
        if (!this.searchTerm.trim()) return this.contacts;
        const term = this.searchTerm.toLowerCase();
        return this.contacts.filter(c =>
            c.username.toLowerCase().includes(term)
        );
    }

    onContactSaved(contact: ContactData) {
        this.showModal = false;
        this.addContact.emit(contact);
    }
}
