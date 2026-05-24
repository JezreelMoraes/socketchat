import { Component } from '@angular/core';
import { AuthService } from '../../core/services/auth.service';
import { Router } from '@angular/router';
import { FormsModule } from '@angular/forms'; // ← FormsModule, não NgModel

@Component({
    selector: 'app-login',
    imports: [
        FormsModule
    ],
    templateUrl: './login.component.html',
    styleUrl: './login.component.scss',
    standalone: true
})
export class LoginComponent {
    username = '';
    number = '';

    constructor(private auth: AuthService, private router: Router) {}

    login() {
        if (!this.username.trim() || !this.isValidPhone(this.number)) return;
        this.auth.saveUser({ username: this.username, number: this.number });
        this.router.navigate(['/chat']);
    }

    private isValidPhone(v: string) {
        return /^\d{11}$/.test(v.replace(/\D/g, ''));
    }
}
