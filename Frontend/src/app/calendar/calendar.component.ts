import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FullCalendarModule } from '@fullcalendar/angular';
import dayGridPlugin from '@fullcalendar/daygrid';
import timeGridPlugin from '@fullcalendar/timegrid';
import interactionPlugin from '@fullcalendar/interaction';
import { FormsModule } from '@angular/forms';
import { HttpClient, HttpHeaders } from '@angular/common/http';

@Component({
  selector: 'app-calendar',
  standalone: true,
  imports: [CommonModule, FullCalendarModule, FormsModule],
  templateUrl: './calendar.component.html',
  styleUrls: ['./calendar.component.css']
})
export class CalendarComponent implements OnInit {

  events: any[] = [];
  showPopup = false;
  selectedEvent: any = {};

  calendarOptions: any = {
    plugins: [dayGridPlugin, timeGridPlugin, interactionPlugin],
    initialView: 'dayGridMonth',
    editable: false,
    selectable: true,
    events: [],
    headerToolbar: {
      left: 'prev,next today',
      center: 'title',
      right: 'dayGridMonth,timeGridWeek,timeGridDay'
    },
    eventClick: (info: any) => {
      // Fetch event details by ID and display in the popup
      this.fetchEventDetails(info.event.id);
    }
  };

  newTodo = { 
    title: '', 
    description: '', 
    location: '', 
    meetingLink: '', 
    person: '', 
    dueDate: '', 
    priority: 'Medium', 
    eventType: 'Virtual Meet' 
  };

  constructor(private http: HttpClient) {}

  ngOnInit(): void {
    this.loadEvents();
  }

  private getAccessToken(): string {
    return localStorage.getItem('accessToken') || '';
  }

  loadEvents() {
    const accessToken = this.getAccessToken();
    const headers = new HttpHeaders({
      'Authorization': `Bearer ${accessToken}`
    });

    this.http.get<any[]>('http://localhost:8080/api/events', { headers }).subscribe(data => {
      this.events = data.map(event => ({
        title: event.title,
        start: event.dueDate,
        color: event.priority === 'High' ? 'red' : event.priority === 'Medium' ? 'yellow' : 'green',
        extendedProps: {
          description: event.description,
          location: event.location,
          meetingLink: event.meetingLink,
          person: event.person
        },
        id: event.id // Store event ID for later use
      }));
      this.calendarOptions = { ...this.calendarOptions, events: this.events };
    });
  }

  // Fetch event details by ID and show in the popup
  fetchEventDetails(eventId: number) {
    const accessToken = this.getAccessToken();
    const headers = new HttpHeaders({
      'Authorization': `Bearer ${accessToken}`
    });

    // Make API request to fetch event details by ID
    this.http.get(`http://localhost:8080/api/events/${eventId}`, { headers }).subscribe(event => {
      this.selectedEvent = { ...event }; // Populate selectedEvent with the data
      this.showPopup = true; // Open the popup to allow updating
    });
  }

  addSchedule() {
    if (!this.newTodo.title || !this.newTodo.dueDate) return;

    const accessToken = this.getAccessToken();
    const headers = new HttpHeaders({
      'Authorization': `Bearer ${accessToken}`
    });

    const eventPayload = {
      title: this.newTodo.title,
      description: this.newTodo.description,
      location: this.newTodo.location || null,
      meetingLink: this.newTodo.meetingLink || null,
      person: this.newTodo.person || null,
      dueDate: this.newTodo.dueDate,
      priority: this.newTodo.priority,
      eventType: this.newTodo.eventType
    };

    this.http.post('http://localhost:8080/api/events', eventPayload, { headers }).subscribe(() => {
      this.newTodo = { title: '', description: '', location: '', meetingLink: '', person: '', dueDate: '', priority: 'Medium', eventType: 'Virtual Meet' };
      this.loadEvents(); // Refresh calendar
    });
  }

  onEventTypeChange() {
    if (this.newTodo.eventType === 'Online Meet') {
      this.newTodo.location = '';
    }
  }

  updateEvent() {
    const accessToken = this.getAccessToken();
    const headers = new HttpHeaders({
      'Authorization': `Bearer ${accessToken}`
    });

    const eventPayload = {
      title: this.selectedEvent.title,
      description: this.selectedEvent.description,
      location: this.selectedEvent.location || null,
      meetingLink: this.selectedEvent.meetingLink || null,
      person: this.selectedEvent.person || null,
      dueDate: this.selectedEvent.dueDate,
      priority: this.selectedEvent.priority,
      eventType: this.selectedEvent.eventType
    };

    this.http.put(`http://localhost:8080/api/events/${this.selectedEvent.id}`, eventPayload, { headers }).subscribe(() => {
      this.showPopup = false;
      this.loadEvents(); // Refresh calendar
    });
  }

  deleteEvent() {
    const accessToken = this.getAccessToken();
    const headers = new HttpHeaders({
      'Authorization': `Bearer ${accessToken}`
    });

    this.http.delete(`http://localhost:8080/api/events/${this.selectedEvent.id}`, { headers }).subscribe(() => {
      this.showPopup = false;
      this.loadEvents(); // Refresh calendar
    });
  }

  closePopup() {
    this.showPopup = false;
  }

  deleteAllEvents() {
    const accessToken = this.getAccessToken();
    const headers = new HttpHeaders({
      'Authorization': `Bearer ${accessToken}`
    });

    this.http.delete('http://localhost:8080/api/events', { headers }).subscribe(() => {
      this.loadEvents(); // Refresh calendar after deletion
    });
  }
}
