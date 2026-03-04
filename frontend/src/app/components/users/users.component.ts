import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { UserService, User } from '../../services/user.service';
import { HttpHeaders } from '@angular/common/http';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-users',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './users.component.html',
  styleUrl: './users.component.scss'
})
export class UsersComponent implements OnInit {
  users: User[] = [];
  isLoading = true;
  errorMessage = '';

  showModal = false;
  isEditing = false;
  currentUser: any = {
    firstname: '',
    lastname: '',
    email: '',
    password: '',
    role: 'TESTEUR'
  };

  availableRoles = ['TESTEUR', 'PRODUCT_OWNER', 'ADMIN'];

  constructor(
    private userService: UserService,
    private authService: AuthService
  ) { }

  ngOnInit(): void {
    this.loadUsers();
  }

  loadUsers() {
    this.isLoading = true;
    this.userService.getAllUsers().subscribe({
      next: (data) => {
        this.users = data;
        this.isLoading = false;
      },
      error: (err) => {
        this.errorMessage = 'Failed to load users. ' + (err.message || '');
        this.isLoading = false;
        console.error(err);
      }
    });
  }

  openModal(user?: User) {
    this.showModal = true;
    this.errorMessage = '';
    if (user) {
      this.isEditing = true;
      this.currentUser = { ...user, password: '' }; // Password omitted on edit unless changing
    } else {
      this.isEditing = false;
      this.currentUser = {
        firstname: '',
        lastname: '',
        email: '',
        password: '',
        role: 'TESTEUR'
      };
    }
  }

  closeModal() {
    this.showModal = false;
  }

  saveUser() {
    if (this.isEditing) {
      this.userService.updateUser(this.currentUser.id, this.currentUser).subscribe({
        next: () => {
          this.loadUsers();
          this.closeModal();
        },
        error: (err) => {
          this.errorMessage = 'Failed to update user: ' + (err.error?.message || err.message);
        }
      });
    } else {
      this.userService.createUser(this.currentUser).subscribe({
        next: () => {
          this.loadUsers();
          this.closeModal();
        },
        error: (err) => {
          this.errorMessage = 'Failed to create user: ' + (err.error?.message || err.message);
        }
      });
    }
  }

  deleteUser(id: number) {
    if (confirm('Voulez-vous vraiment supprimer cet utilisateur ?')) {
      this.userService.deleteUser(id).subscribe({
        next: () => {
          this.loadUsers();
        },
        error: (err) => {
          this.errorMessage = 'Failed to delete user: ' + (err.error?.message || err.message);
        }
      });
    }
  }
}
