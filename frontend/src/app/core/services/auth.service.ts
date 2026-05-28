import { Inject, Injectable, PLATFORM_ID } from '@angular/core';
import { Router } from '@angular/router';
import { tap } from 'rxjs/operators';
import { UserLogin } from '../models/user-login';
import { Contact } from '../models/contact';
import { isPlatformBrowser } from '@angular/common';
import { RequestService } from './request.service';
import { AuthorizedUser } from '../models/authorized-user';

@Injectable({ providedIn: 'root' })
export class AuthService {

    private readonly TOKEN_KEY = 'auth_token';
    private readonly USER_KEY = 'auth_user';

    private _currentUser: Contact | null = null;

    constructor(
        private request: RequestService,
        private router: Router,
        @Inject(PLATFORM_ID) private platformId: Object
    ) {
        this.restoreUser();
    }

    register(userRegister: UserRegister) {
        return this.request.post<AuthorizedUser>('/auth/register', userRegister).pipe(
            tap(res => {
                this.saveToken(res.token);
                this.saveUser(res.user);
            })
        );
    }

    // --- Login ---

    login(userLogin: UserLogin) {
        return this.request.post<AuthorizedUser>('/auth/login', userLogin).pipe(
            tap(res => {
                this.saveToken(res.token);
                this.saveUser(res.user);
            })
        );
    }

    // --- Estado ---

    isLoggedIn(): boolean {
        if (!isPlatformBrowser(this.platformId)) return false;
        return !!this.getToken() && !!this._currentUser;
    }

    currentUser(): Contact {
        if (!this._currentUser) throw new Error('Usuário não autenticado');
        return this._currentUser;
    }

    getToken(): string | null {
        if (!isPlatformBrowser(this.platformId)) return null;
        return sessionStorage.getItem(this.TOKEN_KEY);
    }

    // --- Logout ---

    logout() {
        if (isPlatformBrowser(this.platformId)) {
            sessionStorage.removeItem(this.TOKEN_KEY);
            sessionStorage.removeItem(this.USER_KEY);
        }

        this._currentUser = null;
        this.router.navigate(['/login']);
    }

    // --- Internos ---

    private saveToken(token: string) {
        if (!isPlatformBrowser(this.platformId)) return;
        sessionStorage.setItem(this.TOKEN_KEY, token);
    }

    saveUser(userLogin: UserLogin) {
        this._currentUser = new Contact({ ...userLogin });
        if (!isPlatformBrowser(this.platformId)) return;
        sessionStorage.setItem(this.USER_KEY, JSON.stringify(userLogin));
    }

    private restoreUser() {
        if (!isPlatformBrowser(this.platformId)) return;

        const raw = sessionStorage.getItem(this.USER_KEY);
        if (raw) {
            const userLogin: UserLogin = JSON.parse(raw);
            this._currentUser = new Contact({ ...userLogin });
        }
    }
}
