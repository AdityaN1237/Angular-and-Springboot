import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { QuillModule } from 'ngx-quill';
import { HttpClient, HttpHeaders } from '@angular/common/http';

interface Note {
  id: number;
  title: string;
  description: string;
  tags: string;
  createdAt: string;
  updatedAt: string;
  priority: 'Low' | 'Medium' | 'High';
}

@Component({
  selector: 'app-notes',
  standalone: true,
  imports: [CommonModule, FormsModule, QuillModule],
  templateUrl: './notes.component.html',
  styleUrls: ['./notes.component.css']
})
export class NotesComponent implements OnInit {

  notes: Note[] = [];
  newNote: Partial<Note> = { title: '', description: '', tags: '', priority: 'Medium' };
  editingNoteId: number | null = null;

  private apiUrl = 'http://localhost:8080/api/notes';

  // Pagination
  currentPage = 1;
  pageSize = 3;
  totalPages = 1;

  constructor(private http: HttpClient) { }

  ngOnInit(): void {
    this.loadNotes();
  }

  private getAuthHeaders(): HttpHeaders {
    const accessToken = localStorage.getItem('accessToken');
    return new HttpHeaders({
      'Authorization': `Bearer ${accessToken}`,
      'Content-Type': 'application/json'
    });
  }

  loadNotes() {
    this.http.get<Note[]>(this.apiUrl, { headers: this.getAuthHeaders() })
      .subscribe(data => {
        this.notes = data;
        this.totalPages = Math.ceil(this.notes.length / this.pageSize);
      });
  }

  createNote() {
    if (!this.newNote.title || !this.newNote.description) return;

    const payload = {
      title: this.newNote.title,
      description: this.newNote.description,
      tags: this.newNote.tags,
      priority: this.newNote.priority?.toUpperCase()
    };

    this.http.post<Note>(this.apiUrl, payload, { headers: this.getAuthHeaders() })
      .subscribe(() => {
        this.loadNotes();
        this.resetForm();
      });
  }

  startEdit(note: Note) {
    this.editingNoteId = note.id;
    const formattedPriority = note.priority.charAt(0).toUpperCase() + note.priority.slice(1).toLowerCase();
    this.newNote = { ...note, priority: formattedPriority as 'Low' | 'Medium' | 'High' };
  }

  saveUpdate() {
    if (!this.editingNoteId) return;

    const payload = {
      title: this.newNote.title,
      description: this.newNote.description,
      tags: this.newNote.tags,
      priority: this.newNote.priority?.toUpperCase()
    };

    this.http.put(`${this.apiUrl}/${this.editingNoteId}`, payload, { headers: this.getAuthHeaders() })
      .subscribe(() => {
        this.loadNotes();
        this.resetForm();
      });
  }

  deleteNote(id?: number) {
    if (id == null) return;
    this.http.delete(`${this.apiUrl}/${id}`, { headers: this.getAuthHeaders() })
      .subscribe(() => this.loadNotes());
  }

  deleteAllNotes() {
    this.http.delete(this.apiUrl, { headers: this.getAuthHeaders() })
      .subscribe(() => this.loadNotes());
  }

  resetForm() {
    this.newNote = { title: '', description: '', tags: '', priority: 'Medium' };
    this.editingNoteId = null;
  }

  // Pagination controls
  get paginatedNotes(): Note[] {
    const start = (this.currentPage - 1) * this.pageSize;
    return this.notes.slice(start, start + this.pageSize);
  }

  goToPage(page: number) {
    if (page < 1 || page > this.totalPages) return;
    this.currentPage = page;
  }
}
