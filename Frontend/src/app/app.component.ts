import { Component } from '@angular/core';
import { RouterModule } from '@angular/router'; // important
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-root',
  standalone: true,           // ✅ must be standalone
  imports: [RouterModule, CommonModule],  // ✅ allow <router-outlet> & routerLink
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.css']
})
export class AppComponent { }
