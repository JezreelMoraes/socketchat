import { Component, EventEmitter, Output } from '@angular/core';
import { FormsModule } from '@angular/forms';

export interface NewContact {
    name: string;
    phoneNumber: string;
}

@Component({
    selector: 'app-add-contact-modal',
    standalone: true,
    imports: [FormsModule],
    templateUrl: './add-contact-modal.component.html',
    styleUrl: './add-contact-modal.component.scss'
})
export class AddContactModalComponent {
    @Output() close = new EventEmitter<void>();
    @Output() saved = new EventEmitter<NewContact>();

    name = '';
    number = '';

    save() {
        if (!this.name.trim() || !this.number.trim()) return;

        this.saved.emit({ name: this.name.trim(), phoneNumber: this.number.trim() });
        this.name = '';
        this.number = '';
    }

    onBackdropClick(e: MouseEvent) {
        if ((e.target as HTMLElement).classList.contains('modal-backdrop')) {
            this.close.emit();
        }
    }
}
