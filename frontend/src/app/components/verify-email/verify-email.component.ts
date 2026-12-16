import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-verify-email',
  standalone: false,
  template: `
    <section class="auth-status-page">
      <h1>Email verification</h1>
      <p>{{ message }}</p>
      <a routerLink="/account">Continue to Login</a>
    </section>
  `,
  styles: [`
    .auth-status-page { min-height:60vh; display:grid; place-content:center; text-align:center; padding:40px; }
    .auth-status-page h1 { font-family:'Cormorant Garamond',serif; font-size:48px; }
    .auth-status-page a { margin:20px auto 0; background:#742d49; color:#fff; padding:12px 20px; }
  `]
})
export class VerifyEmailComponent implements OnInit {
  message = 'Verifying your email...';

  constructor(private route: ActivatedRoute, private auth: AuthService) {}

  ngOnInit(): void {
    const token = this.route.snapshot.queryParamMap.get('token');
    if (!token) {
      this.message = 'The verification link is missing a token.';
      return;
    }
    this.auth.verifyEmail(token).subscribe({
      next: (response) => this.message = response.message,
      error: (error) => this.message = error.error?.message || 'Email verification failed.'
    });
  }
}
