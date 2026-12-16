import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting, HttpTestingController } from '@angular/common/http/testing';
import { describe, it, expect, beforeEach, afterEach } from 'vitest';
import { AuthService } from './auth.service';

const memoryStorage = new Map<string, string>();
Object.defineProperty(globalThis, 'localStorage', {
  value: {
    getItem: (key: string) => memoryStorage.get(key) ?? null,
    setItem: (key: string, value: string) => memoryStorage.set(key, value),
    removeItem: (key: string) => memoryStorage.delete(key),
    clear: () => memoryStorage.clear()
  },
  configurable: true
});

describe('AuthService', () => {
  let service: AuthService;
  let http: HttpTestingController;

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({
      providers: [
        AuthService,
        provideHttpClient(),
        provideHttpClientTesting()
      ]
    });
    service = TestBed.inject(AuthService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    http.verify();
  });

  it('stores a JWT and authenticated user after login', () => {
    const payload = btoa(JSON.stringify({
      exp: Math.floor(Date.now() / 1000) + 3600
    }));
    const token = `header.${payload}.signature`;

    service.login('customer@example.com', 'secure123').subscribe();

    const request = http.expectOne('http://localhost:8080/api/auth/login');
    request.flush({
      accessToken: token,
      userId: 1,
      name: 'Test Customer',
      email: 'customer@example.com',
      role: 'CUSTOMER'
    });

    expect(service.getToken()).toBe(token);
    expect(service.isAuthenticated()).toBe(true);
    expect(service.user?.email).toBe('customer@example.com');
  });

  it('clears authentication state on logout', () => {
    localStorage.setItem('little-spark-token', 'test-token');
    service.logout().subscribe();

    const request = http.expectOne('http://localhost:8080/api/auth/logout');
    request.flush({ message: 'Logged out successfully.' });

    expect(service.getToken()).toBeNull();
    expect(service.user).toBeNull();
  });
});
