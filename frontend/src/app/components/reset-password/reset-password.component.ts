import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-reset-password',
  standalone: false,
  template: `
    <section class="reset-page">
      <h1>Reset password</h1>
      <input type="password" [(ngModel)]="password" placeholder="New password (minimum 8 characters)" />
      <button (click)="reset()">Reset Password</button>
      <p>{{ message }}</p>
    </section>
  `,
  styles: [`
    .reset-page { min-height:60vh; display:grid; place-content:center; gap:12px; width:min(440px,calc(100% - 40px)); margin:auto; text-align:center; }
    .reset-page h1 { font-family:'Cormorant Garamond',serif; font-size:48px; }
    .reset-page input,.reset-page button { width:100%; padding:13px; }
    .reset-page button { border:0; background:#742d49; color:#fff; }
  `]
})
export class ResetPasswordComponent implements OnInit {
  token = '';
  password = '';
  message = '';

  constructor(
    private route: ActivatedRoute,
    private auth: AuthService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.token = this.route.snapshot.queryParamMap.get('token') || '';
  }

  reset(): void {
    if (!this.token) {
      this.message = 'The reset link is missing a token.';
      return;
    }
    if (this.password.length < 8) {
      this.message = 'Password must contain at least 8 characters.';
      return;
    }
    this.auth.resetPassword(this.token, this.password).subscribe({
      next: (response) => {
        this.message = response.message;
        window.setTimeout(() => this.router.navigate(['/account']), 900);
      },
      error: (error) => this.message = error.error?.message || 'Password reset failed.'
    });
  }
}
