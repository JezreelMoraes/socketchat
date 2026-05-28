import { Injectable } from '@angular/core';
import { RequestService } from './request.service';
import { ContactData } from '../models/contact-data';

@Injectable({ providedIn: 'root' })
export class ContactService {

    constructor(private request: RequestService) {}

    create(contactData: ContactData) {
        return this.request.post<ContactData>('/contacts', contactData);
    }

    get(id: string) {
        return this.request.get<ContactData>(`/contacts/${id}`);
    }

}
