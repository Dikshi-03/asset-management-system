import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../auth';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './login.html',
  styleUrl: './login.css'
})
export class Login {

  email = '';
  password = '';
  errorMessage = '';

  constructor(
    private authService: AuthService,
    private router: Router
  ) {}

  login() {

    this.errorMessage = '';

    this.authService.login(this.email, this.password).subscribe({

      next: (response) => {

        localStorage.clear();

        localStorage.setItem('userId', response.userId);
        localStorage.setItem('firstName', response.firstName);
        localStorage.setItem('lastName', response.lastName);
        localStorage.setItem('email', response.email);
        localStorage.setItem('role', response.role);

        if (response.role === 'ADMIN') {

          this.router.navigate(['/assets']);

        } else if (response.role === 'USER') {

          this.router.navigate(['/']);

        } else {

          this.errorMessage = 'Invalid role assigned to user.';

        }

      },

      error: () => {

        this.errorMessage = 'Invalid email or password';

      }

    });

  }

}