import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient, HttpHeaders } from '@angular/common/http';

@Component({
  selector: 'app-profile',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './profile.component.html',
  styleUrls: ['./profile.component.css']
})
export class ProfileComponent implements OnInit {

  profileData = {
    firstName: '',
    lastName: '',
    email: '',
    mobile: '',
    role: '',
    avatar: ''
  };

  passwordData = {
    currentPassword: '',
    newPassword: '',
    confirmPassword: ''
  };

  private userId: string | null = localStorage.getItem('userId');
  private accessToken: string | null = localStorage.getItem('accessToken');

  constructor(private http: HttpClient) {}

  ngOnInit() {
    if (this.userId && this.accessToken) {
      this.loadUserProfile();
    } else {
      alert("User not authenticated!");
    }
  }

  loadUserProfile() {
    const headers = new HttpHeaders().set('Authorization', `Bearer ${this.accessToken}`);
    this.http.get<any>(`http://localhost:8080/api/users/${this.userId}`, { headers })
      .subscribe((response) => {
        this.profileData = {
          firstName: response.firstName,
          lastName: response.lastName,
          email: response.email,
          mobile: response.mobileNo,
          role: response.role,
          avatar: '' // Set avatar if available
        };
      }, (error) => {
        alert('Failed to load profile data');
      });
  }

  saveProfile() {
    if (!this.userId || !this.accessToken) {
      alert('User is not authenticated');
      return;
    }
    const headers = new HttpHeaders().set('Authorization', `Bearer ${this.accessToken}`);
    this.http.put(`http://localhost:8080/api/users/${this.userId}`, this.profileData, { headers })
      .subscribe(() => alert('Profile updated successfully!'), (error) => {
        alert('Failed to update profile');
      });
  }

  changePassword() {
    if(this.passwordData.newPassword !== this.passwordData.confirmPassword) {
      alert("New passwords do not match!");
      return;
    }
    const headers = new HttpHeaders().set('Authorization', `Bearer ${this.accessToken}`);
    this.http.put(`http://localhost:8080/api/profile/password`, this.passwordData, { headers })
      .subscribe(() => {
        alert('Password changed successfully!');
        this.passwordData = { currentPassword:'', newPassword:'', confirmPassword:'' };
      }, (error) => {
        alert('Failed to change password');
      });
  }

  onAvatarChange(event: any) {
    const file = event.target.files[0];
    if(file) {
      const reader = new FileReader();
      reader.onload = () => this.profileData.avatar = reader.result as string;
      reader.readAsDataURL(file);
    }
  }
}
