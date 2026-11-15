import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-header',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './header.html',
  styleUrl: './header.css'
})
export class Header {

  pageTitle = 'Asset Management System';

  firstName = localStorage.getItem('firstName') || 'User';
  role = localStorage.getItem('role') || 'USER';

  getInitial(): string {
    return this.firstName.charAt(0).toUpperCase();
  }

}