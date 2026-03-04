import { Routes } from '@angular/router';
import { UploadComponent } from './components/upload/upload.component';
import { JobProgressComponent } from './components/job-progress/job-progress.component';
import { DashboardComponent } from './components/dashboard/dashboard.component';
import { DiffTableComponent } from './components/diff-table/diff-table.component';
import { LoginComponent } from './components/login/login.component';
import { RegisterComponent } from './components/register/register.component';
import { UsersComponent } from './components/users/users.component';
import { SettingsComponent } from './components/settings/settings.component';
import { AuthGuard } from './guards/auth.guard';
import { RoleGuard } from './guards/role.guard';

import { JobHistoryComponent } from './components/job-history/job-history.component';
import { GuestGuard } from './guards/guest.guard';

export const routes: Routes = [
    { path: '', redirectTo: 'login', pathMatch: 'full' },
    { path: 'login', component: LoginComponent, canActivate: [GuestGuard] },
    { path: 'register', component: RegisterComponent, canActivate: [GuestGuard] },
    { path: 'history', component: JobHistoryComponent, canActivate: [AuthGuard, RoleGuard], data: { roles: ['ADMIN', 'TESTEUR', 'PRODUCT_OWNER'] } },
    { path: 'upload', component: UploadComponent, canActivate: [AuthGuard, RoleGuard], data: { roles: ['ADMIN', 'TESTEUR'] } },
    { path: 'users', component: UsersComponent, canActivate: [AuthGuard, RoleGuard], data: { roles: ['ADMIN'] } },
    { path: 'settings', component: SettingsComponent, canActivate: [AuthGuard, RoleGuard], data: { roles: ['ADMIN'] } },
    { path: 'jobs/:id/progress', component: JobProgressComponent, canActivate: [AuthGuard, RoleGuard], data: { roles: ['ADMIN', 'TESTEUR'] } },
    { path: 'jobs/:id/dashboard', component: DashboardComponent, canActivate: [AuthGuard, RoleGuard], data: { roles: ['ADMIN', 'TESTEUR', 'PRODUCT_OWNER'] } },
    { path: 'jobs/:id/diffs', component: DiffTableComponent, canActivate: [AuthGuard, RoleGuard], data: { roles: ['ADMIN', 'TESTEUR', 'PRODUCT_OWNER'] } },
    { path: '**', redirectTo: 'history' }
];
