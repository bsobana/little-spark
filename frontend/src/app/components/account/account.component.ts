import { Component, OnInit } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { PaymentService } from '../../services/payment.service';

@Component({
  selector: 'app-account',
  standalone: false,
  templateUrl: './account.component.html',
  styleUrls: ['./account.component.scss']
})
export class AccountComponent implements OnInit {
  mode: 'login' | 'register' = 'login';
  submitted = false;
  message = '';
  resetMessage = '';
  orders: any[] = [];
  form = this.fb.group({
    name: [''],
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(8)]]
  });

  constructor(
    private fb: FormBuilder,
    private router: Router,
    private auth: AuthService,
    private payments: PaymentService
  ) {}

  ngOnInit(): void {
    if (this.auth.isAuthenticated()) {
      this.payments.getMyOrders().subscribe({
        next: (orders) => this.orders = orders
      });
    }
  }

  setMode(mode: 'login' | 'register'): void {
    this.mode = mode;
    this.submitted = false;
    this.message = '';
  }

  forgotPassword(): void {
    const email = this.form.controls.email.value || '';
    if (!email) {
      this.resetMessage = 'Enter your email address to reset your password.';
      return;
    }
    this.auth.forgotPassword(email).subscribe({
      next: (response) => this.resetMessage = response.message,
      error: (error) => this.resetMessage = error.error?.message || 'Unable to start password reset.'
    });
  }

  submit(): void {
    this.submitted = true;
    if (this.mode === 'register' && !this.form.controls.name.value?.trim()) return;
    if (this.form.invalid) return;
    const email = this.form.controls.email.value || '';
    const password = this.form.controls.password.value || '';

    if (this.mode === 'register') {
      const name = this.form.controls.name.value || '';
      this.auth.register(name, email, password).subscribe({
        next: (response) => {
          this.message = response.message || 'Registration successful. Please verify your email.';
        },
        error: (error) => {
          this.message = error.error?.message || 'Registration could not be completed.';
        }
      });
      return;
    }

    this.auth.login(email, password).subscribe({
      next: () => {
        this.message = 'Welcome back to Little Spark!';
        window.setTimeout(() => this.router.navigate(['/checkout']), 900);
      },
      error: (error) => {
        this.message = error.error?.message || 'Login failed. Please check your details.';
      }
    });
  }
}
