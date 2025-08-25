import { Component, OnInit, AfterViewInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { Chart, ChartConfiguration, registerables } from 'chart.js';

Chart.register(...registerables);

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.css']
})
export class DashboardComponent implements OnInit, AfterViewInit {

  todos: any[] = [];
  tutorials: any[] = [];
  todoChart: any;
  tutorialChart: any;
  
  // New properties for user counts and chart
  dashboardStats: any = {
    totalUsers: 0,
    adminCount: 0,
    managerCount: 0,
    teamMemberCount: 0
  };
  userStatsChart: any;

  constructor(private http: HttpClient) { }

  ngOnInit(): void {
    this.loadTodos();
    this.loadTutorials();
    this.loadDashboardStats(); // Fetch user stats from API
  }

  ngAfterViewInit(): void {
    this.renderTodoChart();
    this.renderTutorialChart();
    this.renderUserStatsChart(); // Render new chart for user stats
  }

  loadTodos() {
    const accessToken = localStorage.getItem('accessToken'); // get access token
    this.http.get<any[]>('http://localhost:8080/api/todos', {
      headers: {
        'Authorization': `Bearer ${accessToken}`
      }
    }).subscribe({
      next: data => {
        this.todos = data;
        this.renderTodoChart();
      },
      error: err => {
        if (err.status === 401) {
          this.refreshAccessToken().then(() => this.loadTodos());
        } else {
          console.error(err);
        }
      }
    });
  }

  loadTutorials() {
    const accessToken = localStorage.getItem('accessToken'); // get access token
    this.http.get<any[]>('http://localhost:8080/api/tutorials', {
      headers: {
        'Authorization': `Bearer ${accessToken}`
      }
    }).subscribe({
      next: data => {
        this.tutorials = data;
        this.renderTutorialChart();
      },
      error: err => {
        if (err.status === 401) {
          this.refreshAccessToken().then(() => this.loadTutorials());
        } else {
          console.error(err);
        }
      }
    });
  }

  loadDashboardStats() {
    const accessToken = localStorage.getItem('accessToken'); // get access token
    this.http.get<any>('http://localhost:8080/api/users/dashboard-stats', {
      headers: {
        'Authorization': `Bearer ${accessToken}`
      }
    }).subscribe({
      next: data => {
        this.dashboardStats = data; // Set the stats
        this.renderUserStatsChart(); // Render chart when stats are loaded
      },
      error: err => {
        console.error('Failed to load dashboard stats', err);
      }
    });
  }

  // Method to refresh access token using refresh token
  async refreshAccessToken() {
    const refreshToken = localStorage.getItem('refreshToken');
    if (!refreshToken) return;

    try {
      const response: any = await this.http.post('http://localhost:8080/api/auth/refresh', {
        refreshToken
      }).toPromise();

      localStorage.setItem('accessToken', response.accessToken);
    } catch (error) {
      console.error('Failed to refresh token', error);
    }
  }

  getCompletedTodos() { return this.todos.filter(t => t.status === 'Completed').length; }
  getPendingTodos() { return this.todos.filter(t => t.status === 'Pending').length; }
  getPublishedTutorials() { return this.tutorials.filter(t => t.published).length; }
  getUnpublishedTutorials() { return this.tutorials.filter(t => !t.published).length; }

  renderTodoChart() {
    const canvas = document.getElementById('todoChart') as HTMLCanvasElement;
    if (!canvas) return;
    if (this.todoChart) this.todoChart.destroy();

    this.todoChart = new Chart(canvas, {
      type: 'doughnut',
      data: {
        labels: ['Completed', 'Pending'],
        datasets: [{
          label: 'Todos Status',
          data: [this.getCompletedTodos(), this.getPendingTodos()],
          backgroundColor: ['#22c55e', '#facc15']
        }]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false, // 🔑 important
        plugins: {
          legend: { position: 'bottom' }
        }
      }
    });
  }

  renderTutorialChart() {
    const canvas = document.getElementById('tutorialChart') as HTMLCanvasElement;
    if (!canvas) return;
    if (this.tutorialChart) this.tutorialChart.destroy();

    this.tutorialChart = new Chart(canvas, {
      type: 'bar',
      data: {
        labels: ['Published', 'Unpublished'],
        datasets: [{
          label: 'Tutorials Status',
          data: [this.getPublishedTutorials(), this.getUnpublishedTutorials()],
          backgroundColor: ['#6366f1', '#f87171']
        }]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false, // 🔑 important
        plugins: {
          legend: { display: false }
        }
      }
    });
  }

  renderUserStatsChart() {
    const canvas = document.getElementById('userStatsChart') as HTMLCanvasElement;
    if (!canvas) return;
    if (this.userStatsChart) this.userStatsChart.destroy();

    this.userStatsChart = new Chart(canvas, {
      type: 'bar',
      data: {
        labels: ['Total Users', 'Admins', 'Managers', 'Team Members'],
        datasets: [{
          label: 'User Roles',
          data: [
            this.dashboardStats.totalUsers,
            this.dashboardStats.adminCount,
            this.dashboardStats.managerCount,
            this.dashboardStats.teamMemberCount
          ],
          backgroundColor: ['#22c55e', '#facc15', '#6366f1', '#f87171']
        }]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: {
          legend: { display: false }
        }
      }
    });
  }
}
