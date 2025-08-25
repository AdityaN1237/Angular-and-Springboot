import { Component, OnInit } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

interface Tutorial {
  id?: number;
  title: string;
  description: string;
  published: boolean;
}

@Component({
  selector: 'app-tutorials',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './tutorials.component.html',
  styleUrls: ['./tutorials.component.css']
})
export class TutorialsComponent implements OnInit {

  tutorials: Tutorial[] = [];
  newTutorial: Tutorial = { title: '', description: '', published: false };
  isEditMode = false;

  constructor(private http: HttpClient) {}

  ngOnInit(): void {
    this.getAll();
  }

  private getAuthHeaders(): { headers: HttpHeaders } {
    const token = localStorage.getItem('accessToken'); // access token from localStorage
    return {
      headers: new HttpHeaders({
        'Authorization': `Bearer ${token}`
      })
    };
  }
  currentPage = 1;
pageSize = 4; // 5 tutorials per page
totalPages = 1;

paginatedTutorials(): Tutorial[] {
  this.totalPages = Math.ceil(this.tutorials.length / this.pageSize);
  const start = (this.currentPage - 1) * this.pageSize;
  return this.tutorials.slice(start, start + this.pageSize);
}

nextPage() {
  if (this.currentPage < this.totalPages) this.currentPage++;
}

prevPage() {
  if (this.currentPage > 1) this.currentPage--;
}


  getAll() {
    this.http.get<Tutorial[]>('http://localhost:8080/api/tutorials', this.getAuthHeaders())
      .subscribe({
        next: data => this.tutorials = data,
        error: err => {
          if (err.status === 401) this.refreshToken().then(() => this.getAll());
        }
      });
  }

  createOrUpdate() {
    if (this.isEditMode && this.newTutorial.id != null) {
      this.updateTutorial(this.newTutorial.id, this.newTutorial);
    } else {
      this.createTutorial();
    }
  }

  createTutorial() {
    this.http.post<Tutorial>('http://localhost:8080/api/tutorials', this.newTutorial, this.getAuthHeaders())
      .subscribe({
        next: () => { this.resetForm(); this.getAll(); },
        error: err => { if (err.status === 401) this.refreshToken().then(() => this.createTutorial()); }
      });
  }

  edit(tutorial: Tutorial) {
    this.isEditMode = true;
    this.newTutorial = { ...tutorial };
  }

  updateTutorial(id: number, payload: Tutorial) {
    this.http.put<Tutorial>(`http://localhost:8080/api/tutorials/${id}`, payload, this.getAuthHeaders())
      .subscribe({
        next: () => { this.resetForm(); this.getAll(); },
        error: err => { if (err.status === 401) this.refreshToken().then(() => this.updateTutorial(id, payload)); }
      });
  }

  delete(id: number) {
    this.http.delete(`http://localhost:8080/api/tutorials/${id}`, this.getAuthHeaders())
      .subscribe({
        next: () => this.getAll(),
        error: err => { if (err.status === 401) this.refreshToken().then(() => this.delete(id)); }
      });
  }

  deleteAll() {
  this.http.delete('http://localhost:8080/api/tutorials', this.getAuthHeaders())
    .subscribe({
      next: () => {
        // Clear local array immediately
        this.tutorials = [];
        this.currentPage = 1; // reset pagination
        this.totalPages = 1;
      },
      error: err => { 
        if (err.status === 401) this.refreshToken().then(() => this.deleteAll()); 
      }
    });
}

  resetForm() {
    this.newTutorial = { title: '', description: '', published: false };
    this.isEditMode = false;
  }

  private async refreshToken() {
    const refreshToken = localStorage.getItem('refreshToken');
    if (!refreshToken) return;

    try {
      const response: any = await this.http.post('http://localhost:8080/api/auth/refresh', { refreshToken }).toPromise();
      localStorage.setItem('accessToken', response.accessToken);
    } catch (error) {
      console.error('Failed to refresh token', error);
    }
  }
}
