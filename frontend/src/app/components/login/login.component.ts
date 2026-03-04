import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
    selector: 'app-login',
    standalone: true,
    imports: [CommonModule, FormsModule, RouterModule],
    templateUrl: './login.component.html',
    styleUrls: ['./login.component.scss']
})
export class LoginComponent {
    credentials = { email: '', password: '' };
    errorMessage = '';
    isLoading = false;

    constructor(private authService: AuthService, private router: Router) { }

    onSubmit() {
        this.isLoading = true;
        this.errorMessage = '';

        this.authService.login(this.credentials).subscribe({
            next: () => {
                const role = this.authService.currentRole;
                if (role === 'PRODUCT_OWNER') {
                    this.router.navigate(['/history']);
                } else {
                    this.router.navigate(['/upload']);
                }
            },
            error: (err) => {
                this.errorMessage = 'Invalid email or password.';
                this.isLoading = false;
                console.error(err);
            }
        });
    }
}
