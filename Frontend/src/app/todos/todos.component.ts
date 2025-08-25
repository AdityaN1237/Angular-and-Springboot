import { Component, OnInit } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

interface Todo {
  id?: number;
  title: string;
  description: string;
  priority: string;
  category: string;
  status: string;
  dueDate: string;
}

@Component({
  selector: 'app-todos',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './todos.component.html',
  styleUrls: ['./todos.component.css']
})
export class TodosComponent implements OnInit {

  todos: Todo[] = [];
  newTodo: Todo = {
    title: '',
    description: '',
    priority: 'medium',
    category: '',
    status: 'Pending',
    dueDate: ''
  };
  isEditMode = false;

  // Pagination variables
  currentPage = 1;
  pageSize = 3; // number of todos per page
  totalPages = 1;

  constructor(private http: HttpClient) { }

  ngOnInit(): void {
    this.loadTodos();
  }

  private getAuthHeaders(): { headers: HttpHeaders } {
    const token = localStorage.getItem('accessToken');
    return {
      headers: new HttpHeaders({
        'Authorization': `Bearer ${token}`
      })
    };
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

  loadTodos() {
    this.http.get<Todo[]>('http://localhost:8080/api/todos', this.getAuthHeaders())
      .subscribe({
        next: data => this.todos = data,
        error: err => { if (err.status === 401) this.refreshToken().then(() => this.loadTodos()); }
      });
  }

  createOrUpdate() {
    if (this.isEditMode && this.newTodo.id != null) {
      this.updateTodo(this.newTodo.id, this.newTodo);
    } else {
      this.createTodo();
    }
  }
  paginatedTodos(): Todo[] {
    this.totalPages = Math.ceil(this.todos.length / this.pageSize);
    const start = (this.currentPage - 1) * this.pageSize;
    return this.todos.slice(start, start + this.pageSize);
  }

  nextPage() {
    if (this.currentPage < this.totalPages) this.currentPage++;
  }

  prevPage() {
    if (this.currentPage > 1) this.currentPage--;
  }


  createTodo() {
    this.http.post<Todo>('http://localhost:8080/api/todos', this.newTodo, this.getAuthHeaders())
      .subscribe({
        next: () => { this.resetForm(); this.loadTodos(); },
        error: err => { if (err.status === 401) this.refreshToken().then(() => this.createTodo()); }
      });
  }

  edit(todo: Todo) {
    this.isEditMode = true;
    this.newTodo = { ...todo };
  }

  updateTodo(id: number, payload: Todo) {
    this.http.put<Todo>(`http://localhost:8080/api/todos/${id}`, payload, this.getAuthHeaders())
      .subscribe({
        next: () => { this.resetForm(); this.loadTodos(); },
        error: err => { if (err.status === 401) this.refreshToken().then(() => this.updateTodo(id, payload)); }
      });
  }

  toggle(id: number) {
    this.http.patch(`http://localhost:8080/api/todos/${id}/toggle`, {}, this.getAuthHeaders())
      .subscribe({
        next: () => this.loadTodos(),
        error: err => { if (err.status === 401) this.refreshToken().then(() => this.toggle(id)); }
      });
  }

  delete(id: number) {
    this.http.delete(`http://localhost:8080/api/todos/${id}`, this.getAuthHeaders())
      .subscribe({
        next: () => this.loadTodos(),
        error: err => { if (err.status === 401) this.refreshToken().then(() => this.delete(id)); }
      });
  }

  deleteAll() {
    this.http.delete('http://localhost:8080/api/todos', this.getAuthHeaders())
      .subscribe({
        next: () => this.loadTodos(),
        error: err => { if (err.status === 401) this.refreshToken().then(() => this.deleteAll()); }
      });
  }


  resetForm() {
    this.newTodo = {
      title: '',
      description: '',
      priority: 'medium',
      category: '',
      status: 'Pending',
      dueDate: ''
    };
    this.isEditMode = false;
  }
}
