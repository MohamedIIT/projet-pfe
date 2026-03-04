import { Component, OnInit } from '@angular/core';
import { RouterOutlet, RouterModule } from '@angular/router';
import { AuthService } from './services/auth.service';
import { Observable, timer, of } from 'rxjs';
import { filter, switchMap, catchError } from 'rxjs/operators';
import { CommonModule } from '@angular/common';
import { ApiService } from './services/api.service';
import { NotificationService, Notification } from './services/notification.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, RouterModule, CommonModule],
  templateUrl: './app.component.html',
  styleUrl: './app.component.scss'
})
export class AppComponent implements OnInit {
  title = 'frontend';
  isLoggedIn$!: Observable<boolean>;
  role$!: Observable<string | null>;
  name$!: Observable<string | null>;
  isRightSidebarCollapsed = false;
  stats$!: Observable<{ total: number, successRate: number }>;
  unreadNotifications$!: Observable<Notification[]>;

  constructor(
    private authService: AuthService,
    private apiService: ApiService,
    private notificationService: NotificationService
  ) { }

  ngOnInit() {
    this.isLoggedIn$ = this.authService.isLoggedIn;
    this.role$ = this.authService.role$;
    this.name$ = this.authService.name$;

    this.stats$ = this.isLoggedIn$.pipe(
      switchMap(loggedIn => {
        if (loggedIn) {
          return timer(0, 10000).pipe(
            switchMap(() => this.apiService.getSystemStats()),
            catchError(() => of({ total: 0, successRate: 0 }))
          );
        }
        return of({ total: 0, successRate: 0 });
      })
    );

    this.unreadNotifications$ = this.isLoggedIn$.pipe(
      switchMap(loggedIn => {
        if (loggedIn && this.authService.currentRole === 'ADMIN') {
          return timer(0, 10000).pipe(
            switchMap(() => this.notificationService.getUnreadNotifications()),
            catchError(() => of([]))
          );
        }
        return of([]);
      })
    );
  }

  markAsRead(id: number) {
    this.notificationService.markAsRead(id).subscribe(() => {
      // Trigger a refresh or local update. For simplicity, next poll handles it.
    });
  }

  markAllAsRead() {
    this.notificationService.markAllAsRead().subscribe();
  }

  logout() {
    this.authService.logout();
  }

  toggleRightSidebar() {
    this.isRightSidebarCollapsed = !this.isRightSidebarCollapsed;
  }
}

