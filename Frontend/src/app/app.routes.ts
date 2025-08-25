// import { Routes } from '@angular/router';

// export const routes: Routes = [];

// import { Routes } from '@angular/router';
// import { TutorialsComponent } from './tutorials/tutorials.component';
// import { CalculatorComponent } from './calculator/calculator.component';
// import { TodosComponent } from './todos/todos.component';

// export const routes: Routes = [
//   { path: 'tutorials', component: TutorialsComponent },
//   { path: 'calculator', component: CalculatorComponent },
//   { path: 'todos', component: TodosComponent },
//   { path: '', redirectTo: '/tutorials', pathMatch: 'full' }
// ];

import { Routes } from '@angular/router';
import { HomepageComponent } from './homepage/homepage.component';
import { LayoutComponent } from './layout/layout.component';
import { CalculatorComponent } from './calculator/calculator.component';
import { TodosComponent } from './todos/todos.component';
import { TutorialsComponent } from './tutorials/tutorials.component';
import { ProfileComponent } from './profile/profile.component';
import { DashboardComponent } from './dashboard/dashboard.component';
import { NotesComponent } from './notes/notes.component';
import { CalendarComponent } from './calendar/calendar.component';
import { LoginComponent } from './login/login.component';
import { SignupComponent } from './signup/signup.component';
import { AddMemberComponent } from './add-member/add-member.component'; // import the new page
import { AssignTaskComponent } from './assign-task/assign-task.component';






export const routes: Routes = [
  { path: '', component: HomepageComponent },  // Homepage with login/signup
  { path: 'login', component: LoginComponent },
  { path: 'signup', component: SignupComponent },
  { path: 'app', component: LayoutComponent, children: [   // Authenticated area
      { path: '', component: DashboardComponent },   // default dashboard
      { path: 'calculator', component: CalculatorComponent },
      { path: 'todos', component: TodosComponent },
      { path: 'tutorials', component: TutorialsComponent },
      { path: 'profile', component: ProfileComponent },
      { path: 'notes', component: NotesComponent },   // NEW ROUTE
      { path: 'calendar', component: CalendarComponent }, // add inside /app children
      { path: 'add-member', component: AddMemberComponent }, // child route
      { path: 'assign-task', component: AssignTaskComponent },


  ]}
];
