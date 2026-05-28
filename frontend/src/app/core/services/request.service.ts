import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { environment } from '../../../enviroments/enviroment';

@Injectable({ providedIn: 'root' })
export class RequestService {

    private readonly BASE_URL = environment.baseApiUrl;

    constructor(private http: HttpClient) {}

    get<R>(path: string, params?: Record<string, string>) {
        return this.http.get<R>(`${this.BASE_URL}${path}`, {
            params: params ? new HttpParams({ fromObject: params }) : undefined
        });
    }

    post<R>(path: string, body: unknown = {}) {
        return this.http.post<R>(`${this.BASE_URL}${path}`, body);
    }

    put<R>(path: string, body: unknown = {}) {
        return this.http.put<R>(`${this.BASE_URL}${path}`, body);
    }

    patch<R>(path: string, body: unknown = {}) {
        return this.http.patch<R>(`${this.BASE_URL}${path}`, body);
    }

    delete<R>(path: string) {
        return this.http.delete<R>(`${this.BASE_URL}${path}`);
    }
}
