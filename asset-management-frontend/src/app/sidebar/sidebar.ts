import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { Router, RouterModule } from '@angular/router';

@Component({
  selector: 'app-sidebar',
  standalone: true,
  imports: [
    CommonModule,
    RouterModule
  ],
  templateUrl: './sidebar.html',
  styleUrl: './sidebar.css'
})
export class Sidebar {

  get role(): string {
    return localStorage.getItem('role') || '';
  }

  constructor(public router: Router) {}

  logout() {
    localStorage.clear();
    this.router.navigate(['/login']);
  }

}