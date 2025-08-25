import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { HttpClient, HttpClientModule } from '@angular/common/http';
import { catchError } from 'rxjs/operators';
import { throwError } from 'rxjs';

@Component({
  selector: 'app-signup',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule, HttpClientModule],
  templateUrl: './signup.component.html',
  styleUrls: ['./signup.component.css']
})
export class SignupComponent {
  signupData = {
    firstName: '',
    lastName: '',
    email: '',
    mobile: '',
    password: '',
    confirmPassword: ''
  };

  loading = false;
  errorMessage = '';
  successMessage = '';

  constructor(private router: Router, private http: HttpClient) {}

  // 🔤 Allow only letters
  allowOnlyAlphabets(event: KeyboardEvent) {
    if (!/[a-zA-Z]/.test(event.key)) event.preventDefault();
  }

  // 🔢 Allow only numbers
  allowOnlyNumbers(event: KeyboardEvent) {
    if (!/[0-9]/.test(event.key)) event.preventDefault();
  }

  // 🚫 Prevent spaces in passwords
  removeSpaces(event: any) {
    event.target.value = event.target.value.replace(/\s/g, '');
  }

  signup(form: any) {
    if (form.invalid || this.signupData.password !== this.signupData.confirmPassword) {
      this.errorMessage = 'Please fix the errors in the form';
      return;
    }

    this.loading = true;
    this.errorMessage = '';
    this.successMessage = '';

    // Prepare payload for API
    const payload = {
      firstName: this.signupData.firstName,
      lastName: this.signupData.lastName,
      email: this.signupData.email,
      mobileNo: this.signupData.mobile,
      password: this.signupData.password,
      confirmPassword: this.signupData.confirmPassword
    };

    this.http.post<any>('http://localhost:8080/api/auth/signup', payload)
      .pipe(
        catchError(err => {
          this.loading = false;
          this.errorMessage = err.error?.message || 'Something went wrong';
          return throwError(() => err);
        })
      )
      .subscribe(res => {
        this.loading = false;
        this.successMessage = res.message || 'User registered successfully';
        // Redirect after 1-2 sec
        setTimeout(() => this.router.navigate(['/login']), 1500);
      });
  }
}
