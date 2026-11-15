import { CommonModule } from '@angular/common';
import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { UserService } from '../services/user';
import Swal from 'sweetalert2';

@Component({
  selector: 'app-users',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule
  ],
  templateUrl: './users.html',
  styleUrl: './users.css'
})
export class Users implements OnInit {

  users: any[] = [];
  allUsers: any[] = [];

  searchText = '';

  showForm = false;

  isEdit = false;

  editId = 0;

  user = {
    firstName: '',
    lastName: '',
    email: '',
    mobile: '',
    department: '',
    designation: '',
    status: 'ACTIVE'
  };

  constructor(
    private userService: UserService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadUsers();
  }

  // ==========================
  // LOAD USERS
  // ==========================

  loadUsers(): void {

    this.userService.getAllUsers().subscribe({

      next: (data) => {

        this.allUsers = data;

        this.users = data;

        // Force Angular to refresh the UI
        this.cdr.detectChanges();

      },

      error: (err) => {

        console.error(err);

        Swal.fire({
          icon: 'error',
          title: 'Error',
          text: 'Unable to load users.',
          confirmButtonColor: '#2563eb'
        });

      }

    });

  }

  // ==========================
  // SEARCH USERS
  // ==========================

  searchUsers(): void {

    const value = this.searchText.toLowerCase().trim();

    if (!value) {

      this.users = [...this.allUsers];
      return;

    }

    this.users = this.allUsers.filter(u =>

      (u.firstName || '').toLowerCase().includes(value) ||

      (u.lastName || '').toLowerCase().includes(value) ||

      (u.email || '').toLowerCase().includes(value) ||

      (u.mobile || '').toLowerCase().includes(value) ||

      (u.department || '').toLowerCase().includes(value) ||

      (u.designation || '').toLowerCase().includes(value) ||

      (u.status || '').toLowerCase().includes(value)

    );

  }

  // ==========================
  // SAVE / UPDATE USER
  // ==========================

  saveUser(): void {

    if (this.isEdit) {

      this.userService.updateUser(this.editId, this.user).subscribe({

        next: () => {

          Swal.fire({
            icon: 'success',
            title: 'Success',
            text: 'User updated successfully!',
            confirmButtonColor: '#2563eb'
          });

          this.cancel();
          this.loadUsers();

        },

        error: (err) => {

          console.error(err);

          Swal.fire({
            icon: 'error',
            title: 'Update Failed',
            text: 'Unable to update the user.',
            confirmButtonColor: '#ef4444'
          });

        }

      });

    } else {

      this.userService.saveUser(this.user).subscribe({

        next: () => {

          Swal.fire({
            icon: 'success',
            title: 'Success',
            text: 'User added successfully!',
            confirmButtonColor: '#2563eb'
          });

          this.cancel();
          this.loadUsers();

        },

        error: (err) => {

          console.error(err);

          Swal.fire({
            icon: 'error',
            title: 'Save Failed',
            text: 'Unable to save the user.',
            confirmButtonColor: '#ef4444'
          });

        }

      });

    }

  }

  // ==========================
  // EDIT USER
  // ==========================

  edit(user: any): void {

    this.showForm = true;

    this.isEdit = true;

    this.editId = user.userId;

    this.user = {
      firstName: user.firstName,
      lastName: user.lastName,
      email: user.email,
      mobile: user.mobile,
      department: user.department,
      designation: user.designation,
      status: user.status
    };

    window.scrollTo({
      top: 0,
      behavior: 'smooth'
    });

  }

  // ==========================
  // DELETE USER
  // ==========================

  delete(id: number): void {

    Swal.fire({
      title: 'Delete User?',
      text: 'This action cannot be undone.',
      icon: 'warning',
      showCancelButton: true,
      confirmButtonColor: '#ef4444',
      cancelButtonColor: '#6b7280',
      confirmButtonText: 'Delete',
      cancelButtonText: 'Cancel'
    }).then((result) => {

      if (result.isConfirmed) {

        this.userService.deleteUser(id).subscribe({

          next: () => {

            Swal.fire({
              icon: 'success',
              title: 'Deleted',
              text: 'User deleted successfully!',
              confirmButtonColor: '#2563eb'
            });

            this.loadUsers();

          },

          error: (err) => {

            console.error(err);

            Swal.fire({
              icon: 'error',
              title: 'Delete Failed',
              text: 'Unable to delete the user.',
              confirmButtonColor: '#ef4444'
            });

          }

        });

      }

    });

  }

  // ==========================
  // CANCEL
  // ==========================

  cancel(): void {

    this.showForm = false;

    this.isEdit = false;

    this.editId = 0;

    this.user = {
      firstName: '',
      lastName: '',
      email: '',
      mobile: '',
      department: '',
      designation: '',
      status: 'ACTIVE'
    };

  }

}