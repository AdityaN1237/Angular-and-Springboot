import { Component, OnInit, ViewChild  } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, NgForm } from '@angular/forms';
import { HttpClient, HttpHeaders } from '@angular/common/http';

interface Member {
  firstName: string;
  lastName: string;
  email: string;
  mobileNo: string;
  password: string;
  confirmPassword: string;
  role: string;
  reportingManagerId: number;
}

@Component({
  selector: 'app-add-member',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './add-member.component.html',
  styleUrls: ['./add-member.component.css']
})
export class AddMemberComponent implements OnInit {

  @ViewChild('memberForm') memberForm: NgForm | undefined; // Reference to the form

  newMember: Member = {
    firstName: '',
    lastName: '',
    email: '',
    mobileNo: '',
    password: '',
    confirmPassword: '',
    role: '',
    reportingManagerId: 0
  };

  availableRoles: string[] = [];
  currentRole: string = '';
  currentUserId: number = 0;
  successMessage = '';
  errorMessage = '';

  // 🔹 New: store users fetched from API
  usersUnderRole: any[] = [];

  constructor(private http: HttpClient) { }

  ngOnInit(): void {
    const role = localStorage.getItem('role');
    const userId = localStorage.getItem('userId');

    if (!role || !userId) {
      this.errorMessage = 'User not authenticated';
      return;
    }

    this.currentRole = role;
    this.currentUserId = Number(userId);

    // Set available roles based on current role
    if (role === 'ADMIN') {
      this.availableRoles = ['MANAGER', 'TEAM_MEMBER'];
    } else if (role === 'MANAGER') {
      this.availableRoles = ['TEAM_MEMBER'];
    }

    // 🔹 Fetch users under role on init
    this.loadUsersUnderRole();
  }

  private getAuthHeaders(): { headers: HttpHeaders } {
    const token = localStorage.getItem('accessToken');
    return { headers: new HttpHeaders({ 'Authorization': `Bearer ${token}` }) };
  }

  async addMember() {
    this.newMember.reportingManagerId = this.currentUserId;

    try {
      const response = await this.http.post(
        `http://localhost:8080/api/users/${this.currentUserId}/add-member`,
        this.newMember,
        this.getAuthHeaders()
      ).toPromise();

      this.successMessage = `Member ${this.newMember.firstName} added successfully`;
      this.errorMessage = '';
      this.resetForm();

      if (this.memberForm) {
        this.memberForm.resetForm(); // Reset form
        this.memberForm.form.markAsPristine(); // Mark as pristine
        this.memberForm.form.markAsUntouched(); // Mark as untouched
      }


      // refresh list after adding
      this.loadUsersUnderRole();
    } catch (err: any) {
      if (err.status === 401) {
        await this.refreshToken();
        this.addMember(); // retry
      } else {
        this.errorMessage = err.error?.message || 'Failed to add member';
        this.successMessage = '';
      }
    }
  }

  private async refreshToken() {
    const refreshToken = localStorage.getItem('refreshToken');
    if (!refreshToken) return;

    try {
      const res: any = await this.http.post('http://localhost:8080/api/auth/refresh', { refreshToken }).toPromise();
      localStorage.setItem('accessToken', res.accessToken);
    } catch (error) {
      console.error('Failed to refresh token', error);
    }
  }

  resetForm() {
    this.newMember = {
      firstName: '',
      lastName: '',
      email: '',
      mobileNo: '',
      password: '',
      confirmPassword: '',
      role: '',
      reportingManagerId: this.currentUserId
    };
  }

  // Pagination
  currentPage = 1;
  pageSize = 4; // users per page
  totalPages = 1;


  paginatedUsers(): any[] {
    this.totalPages = Math.ceil(this.usersUnderRole.length / this.pageSize);
    const start = (this.currentPage - 1) * this.pageSize;
    return this.usersUnderRole.slice(start, start + this.pageSize);
  }

  nextPage() {
    if (this.currentPage < this.totalPages) this.currentPage++;
  }

  prevPage() {
    if (this.currentPage > 1) this.currentPage--;
  }


  // 🔹 New method: fetch users under role
  async loadUsersUnderRole() {
    try {
      this.usersUnderRole = await this.http.get<any[]>(
        'http://localhost:8080/api/users/users-under-role',
        this.getAuthHeaders()
      ).toPromise() || [];
    } catch (error) {
      console.error('Failed to fetch users under role', error);
      this.usersUnderRole = [];
    }
  }

}
