import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';

export const routes: Routes = [
    {
        path: 'register',
        loadComponent: () =>
            import('./features/register/register.component')
                .then(m => m.RegisterComponent)
    }, {
        path: 'login',
        loadComponent: () =>
            import('./features/login/login.component')
                .then(m => m.LoginComponent)
    },
    {
        path: 'chat',
        loadComponent: () =>
            import('./features/chat/chat-page.component')
                .then(m => m.ChatPageComponent),
        canActivate: [authGuard]
    },
    { path: '', redirectTo: 'login', pathMatch: 'full' },
    { path: '**', redirectTo: 'login' }
];
