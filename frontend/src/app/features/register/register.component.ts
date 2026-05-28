import { Component } from '@angular/core';
import { AuthService } from '../../core/services/auth.service';
import { Router, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';

@Component({
    selector: 'app-register',
    imports: [
        FormsModule,
        RouterLink
    ],
    templateUrl: './register.component.html',
    styleUrl: './register.component.scss',
    standalone: true
})
export class RegisterComponent {

    userRegister: UserRegister = {
        username: '',
        password: '',
        phoneNumber: '',
    };

    constructor(
        private auth: AuthService,
        private router: Router
    ) {}

    register() {
        if (!this.userRegister.username.trim()) {
            console.log('Preencha o nome de usuário');
            return;
        }

        if (!this.userRegister.phoneNumber.trim()) {
            console.log('Preencha o número de celular');
            return;
        }

        if (!this.userRegister.password.trim()) {
            console.log('Preencha a senha');
            return;
        }

        this.auth.register(this.userRegister).subscribe({
            next: () => this.router.navigate(['/chat']),
            error: err => console.error('Cadastro falhou', err)
        });
    }
}
