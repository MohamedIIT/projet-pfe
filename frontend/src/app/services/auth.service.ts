import { Injectable, Inject, PLATFORM_ID } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, BehaviorSubject, tap } from 'rxjs';
import { isPlatformBrowser } from '@angular/common';
import { Router } from '@angular/router';

@Injectable({
    providedIn: 'root'
})
export class AuthService {
    private apiUrl = 'http://localhost:8080/api/v1/auth';
    private loggedIn = new BehaviorSubject<boolean>(false);
    private userRole = new BehaviorSubject<string | null>(null);
    private userName = new BehaviorSubject<string | null>(null);

    constructor(
        private http: HttpClient,
        @Inject(PLATFORM_ID) private platformId: Object,
        private router: Router
    ) {
        if (isPlatformBrowser(this.platformId)) {
            this.loggedIn.next(this.hasToken());
            this.userRole.next(localStorage.getItem('user_role'));
            this.userName.next(localStorage.getItem('user_firstname'));
        }
    }

    public get isLoggedIn() {
        return this.loggedIn.asObservable();
    }

    public get role$() {
        return this.userRole.asObservable();
    }

    public get name$() {
        return this.userName.asObservable();
    }

    public get currentRole(): string | null {
        return this.userRole.value;
    }

    private hasToken(): boolean {
        if (isPlatformBrowser(this.platformId)) {
            return !!localStorage.getItem('jwt_token');
        }
        return false;
    }

    getToken(): string | null {
        if (isPlatformBrowser(this.platformId)) {
            return localStorage.getItem('jwt_token');
        }
        return null;
    }

    register(userData: any): Observable<any> {
        return this.http.post<any>(`${this.apiUrl}/register`, userData).pipe(
            tap(res => this.setAuthData(res))
        );
    }

    login(credentials: any): Observable<any> {
        return this.http.post<any>(`${this.apiUrl}/authenticate`, credentials).pipe(
            tap(res => this.setAuthData(res))
        );
    }

    logout() {
        if (isPlatformBrowser(this.platformId)) {
            localStorage.removeItem('jwt_token');
            localStorage.removeItem('user_role');
            localStorage.removeItem('user_firstname');
        }
        this.loggedIn.next(false);
        this.userRole.next(null);
        this.userName.next(null);
        this.router.navigate(['/login']);
    }

    getAllUsers(): Observable<any[]> {
        return this.http.get<any[]>(`${this.apiUrl}/users`);
    }

    private setAuthData(res: any) {
        if (res && res.token) {
            if (isPlatformBrowser(this.platformId)) {
                localStorage.setItem('jwt_token', res.token);
                if (res.role) {
                    localStorage.setItem('user_role', res.role);
                }
                if (res.firstname) {
                    localStorage.setItem('user_firstname', res.firstname);
                }
            }
            if (res.role) this.userRole.next(res.role);
            if (res.firstname) this.userName.next(res.firstname);
            this.loggedIn.next(true);
        }
    }
}
