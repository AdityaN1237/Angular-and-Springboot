import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { HttpClient, HttpClientModule } from '@angular/common/http';
import { catchError } from 'rxjs/operators';
import { throwError } from 'rxjs';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule, HttpClientModule],
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css']
})
export class LoginComponent {
  loginData = { email: '', password: '' };
  loading = false;
  errorMessage = '';
  showPassword = false;  // This controls the password visibility

  constructor(private router: Router, private http: HttpClient) {}

  // 🚫 Remove spaces in password
  removeSpaces(event: any) {
    event.target.value = event.target.value.replace(/\s/g, '');
  }

  // Toggle password visibility
  togglePasswordVisibility() {
    this.showPassword = !this.showPassword;
  }

  login(form: any) {
    if (form.invalid) return;

    this.loading = true;
    this.errorMessage = '';

    const payload = {
      email: this.loginData.email,
      password: this.loginData.password
    };

    this.http.post<any>('http://localhost:8080/api/auth/login', payload)
      .pipe(
        catchError(err => {
          this.loading = false;
          this.errorMessage = err.error?.message || 'Login failed';
          return throwError(() => err);
        })
      )
      .subscribe(res => {
        this.loading = false;

        // Save user info and tokens in localStorage
        localStorage.setItem('userId', res.id);
        localStorage.setItem('role', res.role);
        localStorage.setItem('accessToken', res.accessToken);
        localStorage.setItem('refreshToken', res.refreshToken);

        // Navigate to the main app
        this.router.navigate(['/app']);
      });
  }
}
