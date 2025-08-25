import { Component, OnInit, HostListener } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Router } from '@angular/router';
import { HttpClient, HttpHeaders, HttpClientModule } from '@angular/common/http';

@Component({
  selector: 'app-layout',
  standalone: true,
  imports: [CommonModule, RouterModule, HttpClientModule],
  templateUrl: './layout.component.html',
  styleUrls: ['./layout.component.css']
})
export class LayoutComponent implements OnInit {
  sidebarCollapsed = false;
  profileDropdownOpen = false;
  profileImage: string = 'assets/profile.png'; // Default image
  userRole: string | null = null;
  fullName: string = '';
  formattedRole: string = ''; // Formatted role to show "Admin", "Manager", etc.

  private userId: string | null = localStorage.getItem('userId');
  private accessToken: string | null = localStorage.getItem('accessToken');

  constructor(private router: Router, private http: HttpClient) {}

  ngOnInit() {
    if (this.userId && this.accessToken) {
      this.loadUserProfile();
    } else {
      alert('User is not authenticated!');
    }
  }

  loadUserProfile() {
    const headers = new HttpHeaders().set('Authorization', `Bearer ${this.accessToken}`);
    
    this.http.get<any>(`http://localhost:8080/api/users/${this.userId}`, { headers })
      .subscribe(
        (response) => {
          this.fullName = `${response.firstName} ${response.lastName}`;
          this.userRole = response.role;
          this.formattedRole = this.formatRole(response.role);  // Format role for display
          this.profileImage = response.avatar || 'assets/profile.png'; // Assuming avatar URL is available
        },
        (error) => {
          alert('Failed to load profile data');
        }
      );
  }

  formatRole(role: string): string {
    // Capitalize the first letter and make the rest lowercase
    return role.charAt(0).toUpperCase() + role.slice(1).toLowerCase();
  }

  toggleSidebar() {
    this.sidebarCollapsed = !this.sidebarCollapsed;
  }

  toggleProfileDropdown() {
    this.profileDropdownOpen = !this.profileDropdownOpen;
  }

  // Close dropdown if clicked outside
  @HostListener('document:click', ['$event'])
  closeDropdownOnClickOutside(event: MouseEvent) {
    const profileDiv = document.querySelector('.relative');
    if (profileDiv && !profileDiv.contains(event.target as Node)) {
      this.profileDropdownOpen = false;
    }
  }

  logout() {
    const accessToken = localStorage.getItem('accessToken');
    const refreshToken = localStorage.getItem('refreshToken');

    if (!accessToken) {
      console.warn('No access token found, logging out locally.');
      this.clearLocalAndRedirect();
      return;
    }

    const headers = new HttpHeaders({
      'Authorization': `Bearer ${accessToken}`
    });

    this.http.post<any>('http://localhost:8080/api/auth/logout', {}, { headers })
      .subscribe({
        next: (res) => {
          this.clearLocalAndRedirect();
        },
        error: (err) => {
          console.error('Logout API error:', err);
          this.clearLocalAndRedirect(); // still logout locally even if API fails
        }
      });
  }

  private clearLocalAndRedirect() {
    localStorage.removeItem('accessToken');
    localStorage.removeItem('refreshToken');
    localStorage.removeItem('role');
    localStorage.removeItem('userId');
    this.router.navigate(['/']);
  }

  onProfileError(event: Event) {
    const imgElement = event.target as HTMLImageElement;
    imgElement.src = 'assets/profile.png';
  }
}
