import { Component, EventEmitter, Output } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ContactData } from '../../../../core/models/contact-data';
import { ContactService } from '../../../../core/services/contact.service';

@Component({
    selector: 'app-add-contact-modal',
    standalone: true,
    imports: [FormsModule],
    templateUrl: './add-contact-modal.component.html',
    styleUrl: './add-contact-modal.component.scss'
})
export class AddContactModalComponent {
    @Output() close = new EventEmitter<void>();
    @Output() saved = new EventEmitter<ContactData>();

    contactData: ContactData = { name: '', phoneNumber: '' }

    constructor(private contactService: ContactService) {}

    save() {
        if (!this.contactData.name.trim() || !this.contactData.phoneNumber.trim()) {
            console.log("Informe os dados do contato");
            return
        };

        this.contactService.create(this.contactData).subscribe({
            next: () => {
                this.saved.emit(this.contactData);
                this.contactData = { name: '', phoneNumber: '' };
            },
            error: err => console.error('Cadastro de contato falhou', err)
        });
    }

    onBackdropClick(e: MouseEvent) {
        if ((e.target as HTMLElement).classList.contains('modal-backdrop')) {
            this.close.emit();
        }
    }
}
