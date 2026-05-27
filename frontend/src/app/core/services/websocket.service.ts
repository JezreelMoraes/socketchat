import { inject, Injectable } from '@angular/core';
import { environment } from '../../../enviroments/enviroment';
import { AuthService } from './auth.service';

@Injectable({ providedIn: 'root' })
export class WebsocketService {
    private socket!: WebSocket;
    private listeners = new Map<string, ((data: any) => void)[]>();

    constructor(private auth: AuthService) {}

    connect() {
        this.socket = new WebSocket(environment.wsUrl + '?token=' + this.auth.getToken());

        this.socket.onopen = () => {
            console.log("ws connected");
            this.emit('AFTER_CONNECT', null)
        };

        this.socket.onmessage = (e) => {
            const event = JSON.parse(e.data);
            (this.listeners.get(event.type) || []).forEach(cb => cb(event.data));
        };

        this.socket.onclose = () => setTimeout(() => this.connect(), 1000);
    }

    on<T>(type: string, callback: (data: T) => void) {
        if (!this.listeners.has(type)) this.listeners.set(type, []);
        this.listeners.get(type)!.push(callback);
    }

    send(type: string, data: any) {
        this.socket.send(JSON.stringify({ type, data }));
    }

    private emit(type: string, data: any) {
        (this.listeners.get(type) || []).forEach(cb => cb(data));
    }
}
