export interface LoginRequest {
  username: string;
  password: string;
}

export interface AuthResponse {
  token: string;
  refreshToken: string;
}

export interface Usuario {
  username: string;
  rol: string;
  enabled: boolean;
}

export type Rol = 'ADMIN' | 'ANALISTA' | 'CLIENTE';
