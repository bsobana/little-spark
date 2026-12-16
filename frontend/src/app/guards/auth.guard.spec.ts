import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { describe, it, expect, beforeEach, vi } from 'vitest';
import { AuthGuard } from './auth.guard';
import { AuthService } from '../services/auth.service';

describe('AuthGuard', () => {
  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        AuthGuard,
        { provide: AuthService, useValue: { isAuthenticated: vi.fn() } },
        { provide: Router, useValue: { createUrlTree: vi.fn(() => '/account') } }
      ]
    });
  });

  it('allows authenticated customers', () => {
    const auth = TestBed.inject(AuthService);
    vi.mocked(auth.isAuthenticated).mockReturnValue(true);
    expect(TestBed.inject(AuthGuard).canActivate()).toBe(true);
  });

  it('redirects unauthenticated customers', () => {
    const auth = TestBed.inject(AuthService);
    vi.mocked(auth.isAuthenticated).mockReturnValue(false);
    expect(TestBed.inject(AuthGuard).canActivate()).not.toBe(true);
  });
});
