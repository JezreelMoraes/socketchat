export class ChatSidebarController {

    #conversationList;
    #activeContact;

    onSelectConversation;

    constructor(reference) {
        this.#conversationList = reference.querySelector('.js-conv-list');
    }

    addContact(contact) {
        this.#conversationList.appendChild(contact.conversation.reference);

        contact.onActive = () => {
            this.#updateActiveContact(contact);
            if (this.onSelectConversation) this.onSelectConversation(contact);
        };
    };

    #updateActiveContact(contact) {
        if (this.#activeContact) {
            if (contact.number === this.#activeContact.number) return;
            this.#activeContact.updateActive(false);
        }

        this.#activeContact = contact;
    }
}
