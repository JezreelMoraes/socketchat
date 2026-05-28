import { UserLogin } from './user-login';

export interface AuthorizedUser {
    token: string;
    user: UserLogin
}
