import { Injectable } from '@angular/core';
import { CanActivate, Router, UrlTree } from '@angular/router';
import { AuthService } from '../services/auth.service';
import { Observable, map, take } from 'rxjs';

@Injectable({
    providedIn: 'root'
})
export class GuestGuard implements CanActivate {

    constructor(private authService: AuthService, private router: Router) { }

    canActivate(): Observable<boolean | UrlTree> {
        return this.authService.isLoggedIn.pipe(
            take(1),
            map(isLoggedIn => {
                if (!isLoggedIn) {
                    return true;
                }
                const role = this.authService.currentRole;
                if (role === 'PRODUCT_OWNER') {
                    return this.router.createUrlTree(['/history']);
                }
                return this.router.createUrlTree(['/upload']);
            })
        );
    }
}
