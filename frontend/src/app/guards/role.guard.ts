import { Injectable } from '@angular/core';
import { CanActivate, ActivatedRouteSnapshot, RouterStateSnapshot, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

@Injectable({
  providedIn: 'root'
})
export class RoleGuard implements CanActivate {

  constructor(private authService: AuthService, private router: Router) { }

  canActivate(
    route: ActivatedRouteSnapshot,
    state: RouterStateSnapshot): boolean {

    const expectedRoles: string[] = route.data['roles'];
    const currentRole = this.authService.currentRole;

    if (!currentRole || !expectedRoles.includes(currentRole)) {
      this.authService.logout(); // Clear invalid state to break infinite redirect loops
      this.router.navigate(['/login']); // Redirect to login
      return false;
    }

    return true;
  }
}
