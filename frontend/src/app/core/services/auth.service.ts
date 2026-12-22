import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { BehaviorSubject, Observable, tap } from 'rxjs';
import { LoginRequest, AuthResponse, Usuario } from '../models/auth';

const API = '/api/v1/auth';
const TOKEN_KEY = 'pf_token';
const REFRESH_KEY = 'pf_refresh';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private user$ = new BehaviorSubject<Usuario | null>(null);

  constructor(private http: HttpClient) {}

  login(req: LoginRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${API}/login`, req).pipe(
      tap((res) => {
        localStorage.setItem(TOKEN_KEY, res.token);
        localStorage.setItem(REFRESH_KEY, res.refreshToken);
      })
    );
  }

  refresh(): Observable<AuthResponse> {
    const refresh = localStorage.getItem(REFRESH_KEY);
    if (!refresh) throw new Error('No refresh token');
    return this.http.post<AuthResponse>(`${API}/refresh`, { refreshToken: refresh }).pipe(
      tap((res) => localStorage.setItem(TOKEN_KEY, res.token))
    );
  }

  logout(): void {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(REFRESH_KEY);
    this.user$.next(null);
  }

  getToken(): string | null {
    return localStorage.getItem(TOKEN_KEY);
  }

  isAuthenticated(): boolean {
    return !!this.getToken();
  }

  getUser(): Observable<Usuario | null> {
    return this.user$.asObservable();
  }

  setUser(u: Usuario | null): void {
    this.user$.next(u);
  }
}
