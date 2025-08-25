import { Component, OnInit } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { CommonModule, DatePipe } from '@angular/common';
import { ReactiveFormsModule } from '@angular/forms';



interface Task {
  id?: number;
  title: string;
  description: string;
  priority: string;
  assignedTo: number;
  dueDate: string;
  assignedBy?: number;
}

interface User {
  id: number;
  fullName: string;
  role: string;
}

@Component({
  selector: 'app-assign-task',
  templateUrl: './assign-task.component.html',
  styleUrls: ['./assign-task.component.css'],
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, DatePipe],
})
export class AssignTaskComponent implements OnInit {
  taskForm!: FormGroup;
  tasks: Task[] = [];
  users: User[] = [];
  message = '';
  userId!: number;
  role!: string;
  priorities = ['LOW', 'MEDIUM', 'HIGH'];
  isEditMode = false;
  editTaskId: number | null = null;
  buttonText = 'Create Task';
  formReady = false; // New flag to indicate form initialization

  constructor(private fb: FormBuilder, private http: HttpClient) { }

  ngOnInit(): void {
    const storedUserId = localStorage.getItem('userId');
    const storedRole = localStorage.getItem('role');
    if (!storedUserId || !storedRole) {
      this.message = 'User not logged in or session expired';
      return;
    }

    this.userId = Number(storedUserId);
    this.role = storedRole;

    // Initialize form with default priority = MEDIUM
    this.taskForm = this.fb.group({
      title: ['', Validators.required],
      description: ['', Validators.required],
      priority: ['MEDIUM', Validators.required], // <-- default value
      assignedTo: ['', Validators.required],
      dueDate: ['', Validators.required],
    });

    this.formReady = true;
    this.loadUsers();
    this.loadTasks();
  }


  getHeaders(): HttpHeaders {
    const accessToken = localStorage.getItem('accessToken');
    return new HttpHeaders({
      Authorization: `Bearer ${accessToken || ''}`,
      'Content-Type': 'application/json',
    });
  }

  loadUsers() {
    this.http
      .get<User[]>(`http://localhost:8080/api/tasks/assignable/${this.userId}/${this.role}`, { headers: this.getHeaders() })
      .subscribe({
        next: (res) => (this.users = res),
        error: (err) => (this.message = err.error?.message || 'Error fetching users'),
      });
  }

  loadTasks() {
    this.http
      .get<Task[]>(`http://localhost:8080/api/tasks/${this.userId}/${this.role}`, { headers: this.getHeaders() })
      .subscribe({
        next: (res) => (this.tasks = res),
        error: (err) => (this.message = err.error?.message || 'Error fetching tasks'),
      });
  }

  getUserNameById(id: number | undefined): string {
    if (!id) return '';
    const user = this.users.find((u) => u.id === id);
    return user ? user.fullName : `ID: ${id}`;
  }

  createOrUpdateTask() {
    if (!this.formReady) return; // Ensure form is initialized
    if (this.taskForm.invalid) {
      this.message = 'Please fill all required fields';
      return;
    }

    const payload = this.taskForm.value;

    if (this.isEditMode && this.editTaskId) {
      this.http
        .put<Task>(`http://localhost:8080/api/tasks/${this.editTaskId}/${this.userId}/${this.role}`, payload, { headers: this.getHeaders() })
        .subscribe({
          next: (res) => {
            this.message = 'Task updated successfully';
            this.updateTaskInList(res);
            this.resetForm();
          },
          error: (err) => (this.message = err.error?.message || 'Error updating task'),
        });
    } else {
      this.http
        .post<Task>(`http://localhost:8080/api/tasks/${this.userId}/${this.role}`, payload, { headers: this.getHeaders() })
        .subscribe({
          next: (res) => {
            this.message = 'New task assigned successfully';
            this.tasks.push(res);
            this.resetForm();
          },
          error: (err) => (this.message = err.error?.message || 'Error creating task'),
        });
    }
  }

  editTask(task: Task) {
    this.isEditMode = true;
    this.editTaskId = task.id || null;
    this.buttonText = 'Update Task';
    this.taskForm.patchValue({
      title: task.title,
      description: task.description,
      priority: task.priority,
      assignedTo: task.assignedTo,
      dueDate: task.dueDate,
    });
    this.message = '';
  }

  deleteTask(taskId: number) {
    this.http
      .delete(`http://localhost:8080/api/tasks/${taskId}/${this.userId}/${this.role}`, { headers: this.getHeaders() })
      .subscribe({
        next: () => {
          // remove task locally for realtime update
          this.tasks = this.tasks.filter((t) => t.id !== taskId);
          this.message = `Task ${taskId} deleted successfully`;
        },
        error: (err) => {
          this.message = err.error?.message || 'Error deleting task';
        },
      });
  }

  deleteAllTasks() {
    this.http
      .delete(`http://localhost:8080/api/tasks/all/${this.userId}/${this.role}`, { headers: this.getHeaders() })
      .subscribe({
        next: () => {
          this.tasks = []; // clear all tasks
          this.message = 'All tasks deleted successfully';
        },
        error: (err) => {
          this.message = err.error?.message || 'Error deleting all tasks';
        },
      });
  }


  private updateTaskInList(updatedTask: Task) {
    const index = this.tasks.findIndex((t) => t.id === updatedTask.id);
    if (index !== -1) this.tasks[index] = updatedTask;
  }

  // private resetForm() {
  //   this.taskForm.reset();
  //   this.isEditMode = false;
  //   this.editTaskId = null;
  //   this.buttonText = 'Create Task';
  // }
  resetForm() {
    this.taskForm.reset();
    this.isEditMode = false;
    this.editTaskId = null;
    this.buttonText = 'Create Task';
  }


  // Pagination variables
  currentPage = 1;
  pageSize = 3; // tasks per page
  totalPages = 1;


  paginatedTasks(): Task[] {
    this.totalPages = Math.ceil(this.tasks.length / this.pageSize);
    const start = (this.currentPage - 1) * this.pageSize;
    return this.tasks.slice(start, start + this.pageSize);
  }

  nextPage() {
    if (this.currentPage < this.totalPages) this.currentPage++;
  }

  prevPage() {
    if (this.currentPage > 1) this.currentPage--;
  }


}
