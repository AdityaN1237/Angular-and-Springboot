import { Component } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-calculator',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './calculator.component.html',
  styleUrls: ['./calculator.component.css']
})
export class CalculatorComponent {
  // Mode toggle: simple or scientific
  calculatorMode: 'simple' | 'scientific' = 'simple';

  // Simple calculator
  expression = '';

  // Scientific calculator
  scientificExpression = '';

  // Unified history
  history: any[] = [];
  scientificHistory: any[] = [];

  // Pagination
  currentPage = 1;
  itemsPerPage = 6;

  constructor(private http: HttpClient) {
    this.loadHistory();
    this.loadScientificHistory();
  }

  // 🔹 Unified and sorted history
  get combinedHistory() {
    return [...this.history, ...this.scientificHistory].sort(
      (a, b) => new Date(b.timestamp).getTime() - new Date(a.timestamp).getTime()
    );
  }

  // 🔹 Pagination helpers
  paginatedHistory() {
    const start = (this.currentPage - 1) * this.itemsPerPage;
    return this.combinedHistory.slice(start, start + this.itemsPerPage);
  }

  totalPages() {
    return Math.ceil(this.combinedHistory.length / this.itemsPerPage) || 1;
  }

  nextPage() { if (this.currentPage < this.totalPages()) this.currentPage++; }
  prevPage() { if (this.currentPage > 1) this.currentPage--; }

  // 🔹 Headers helper
  private getHeaders(): { headers: HttpHeaders } {
    const accessToken = localStorage.getItem('accessToken');
    if (!accessToken) throw new Error('Access token missing');
    return { headers: new HttpHeaders({ 'Authorization': `Bearer ${accessToken}` }) };
  }

  // 🔹 Refresh token
  private async refreshAccessToken(): Promise<void> {
    const refreshToken = localStorage.getItem('refreshToken');
    if (!refreshToken) throw new Error('Refresh token missing');

    try {
      const response: any = await this.http.post(
        'http://localhost:8080/api/auth/refresh',
        { refreshToken }
      ).toPromise();
      localStorage.setItem('accessToken', response.accessToken);
    } catch (err) {
      console.error('Failed to refresh token', err);
      localStorage.removeItem('accessToken');
      localStorage.removeItem('refreshToken');
    }
  }

  // 🔹 Append value for simple calculator
  appendSimple(value: string) { this.expression += value; }

  // 🔹 Simple calculator
  calculate() {
    if (!this.expression) return;
    this.http.post('http://localhost:8080/api/calculator/operations',
      { expression: this.expression }, this.getHeaders())
      .subscribe({
        next: () => { this.expression = ''; this.loadHistory(); },
        error: async err => { if (err.status === 401) { await this.refreshAccessToken(); this.calculate(); } else console.error(err); }
      });
  }

  loadHistory() {
    this.http.get<any[]>('http://localhost:8080/api/calculator/history', this.getHeaders())
      .subscribe({
        next: data => { this.history = data; this.currentPage = 1; },
        error: async err => { if (err.status === 401) { await this.refreshAccessToken(); this.loadHistory(); } else console.error(err); }
      });
  }

  // 🔹 Scientific calculator
  appendScientific(value: string) { this.scientificExpression += value; }
  clearScientific() { this.scientificExpression = ''; }

  calculateScientific() {
    if (!this.scientificExpression) return;
    this.http.post('http://localhost:8080/api/calculator/operations',
      { expression: this.scientificExpression }, this.getHeaders())
      .subscribe({
        next: () => { this.scientificExpression = ''; this.loadScientificHistory(); },
        error: async err => { if (err.status === 401) { await this.refreshAccessToken(); this.calculateScientific(); } else console.error(err); }
      });
  }

  loadScientificHistory() {
    this.http.get<any[]>('http://localhost:8080/api/calculator/history', this.getHeaders())
      .subscribe({
        next: data => { this.scientificHistory = data; this.currentPage = 1; },
        error: async err => { if (err.status === 401) { await this.refreshAccessToken(); this.loadScientificHistory(); } else console.error(err); }
      });
  }

  // 🔹 Delete history entry
  delete(id: number) {
    this.http.delete(`http://localhost:8080/api/calculator/history/${id}`, this.getHeaders())
      .subscribe({
        next: () => { this.loadHistory(); this.loadScientificHistory(); },
        error: async err => { if (err.status === 401) { await this.refreshAccessToken(); this.delete(id); } else console.error(err); }
      });
  }

  // 🔹 Clear all history
  clearAll() {
    this.http.delete('http://localhost:8080/api/calculator/history', this.getHeaders())
      .subscribe({
        next: () => { this.loadHistory(); this.loadScientificHistory(); },
        error: async err => { if (err.status === 401) { await this.refreshAccessToken(); this.clearAll(); } else console.error(err); }
      });
  }
}
