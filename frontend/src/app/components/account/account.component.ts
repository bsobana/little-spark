import { Component } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { Router } from '@angular/router';

@Component({
  selector: 'app-account',
  standalone: false,
  templateUrl: './account.component.html',
  styleUrls: ['./account.component.scss']
})
export class AccountComponent {
  mode: 'login' | 'register' = 'login';
  submitted = false;
  message = '';
  form = this.fb.group({
    name: [''],
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(6)]]
  });

  constructor(private fb: FormBuilder, private router: Router) {}

  setMode(mode: 'login' | 'register'): void {
    this.mode = mode;
    this.submitted = false;
    this.message = '';
  }

  submit(): void {
    this.submitted = true;
    if (this.mode === 'register' && !this.form.controls.name.value?.trim()) return;
    if (this.form.invalid) return;
    localStorage.setItem('little-spark-user', JSON.stringify({
      name: this.form.controls.name.value || this.form.controls.email.value?.split('@')[0],
      email: this.form.controls.email.value
    }));
    this.message = this.mode === 'login' ? 'Welcome back to Little Spark!' : 'Your Little Spark account is ready!';
    window.setTimeout(() => this.router.navigate(['/']), 900);
  }
}
