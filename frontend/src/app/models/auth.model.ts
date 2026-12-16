export type UserRole = 'CUSTOMER' | 'ADMIN';

export interface AuthUser {
  userId: number;
  name: string;
  email: string;
  role: UserRole;
}

export interface AuthResponse {
  accessToken?: string;
  tokenType?: string;
  expiresInMinutes?: number;
  userId?: number;
  name?: string;
  email?: string;
  role?: UserRole;
  message?: string;
}
