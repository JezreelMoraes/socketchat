import { Component } from '@angular/core';
import { AuthService } from '../../core/services/auth.service';
import { Router, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { UserLogin } from '../../core/models/user-login'; // ← FormsModule, não NgModel

@Component({
    selector: 'app-login',
    imports: [
        FormsModule,
        RouterLink
    ],
    templateUrl: './login.component.html',
    styleUrl: './login.component.scss',
    standalone: true
})
export class LoginComponent {

    userLogin: UserLogin = { username: '', password: '', phoneNumber: '' };

    constructor(
        private auth: AuthService,
        private router: Router
    ) { }

    login() {
        if (!this.userLogin.username.trim() || !this.userLogin.password.trim()) {
            console.log("Preencha as credenciais");
            return
        }

        this.auth.login(this.userLogin).subscribe({
            next: () => this.router.navigate(['/chat']),
            error: err => console.error('Login falhou', err)
        });
    }
}
