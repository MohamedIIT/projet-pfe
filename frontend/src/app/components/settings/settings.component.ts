import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../services/api.service';

@Component({
  selector: 'app-settings',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './settings.component.html',
  styleUrl: './settings.component.scss'
})
export class SettingsComponent implements OnInit {
  configFile: File | null = null;
  configFileName: string = '';
  isUploading = false;
  errorMessage = '';
  successMessage = '';

  configStatus: any = { hasConfig: false };
  isLoadingStatus = true;

  constructor(private apiService: ApiService) { }

  ngOnInit() {
    this.checkConfigStatus();
  }

  checkConfigStatus() {
    this.isLoadingStatus = true;
    this.apiService.getGlobalConfigStatus().subscribe({
      next: (res) => {
        this.configStatus = res;
        this.isLoadingStatus = false;
      },
      error: (err) => {
        console.error(err);
        this.errorMessage = "Impossible de récupérer le statut de la configuration.";
        this.isLoadingStatus = false;
      }
    });
  }

  onFileSelected(event: any) {
    const file = event.target.files[0];
    if (file) {
      this.configFile = file;
      this.configFileName = file.name;
    }
  }

  onSubmit() {
    if (!this.configFile) {
      this.errorMessage = 'Veuillez sélectionner un fichier YAML.';
      return;
    }

    this.isUploading = true;
    this.errorMessage = '';
    this.successMessage = '';

    this.apiService.uploadGlobalConfig(this.configFile).subscribe({
      next: (res) => {
        this.isUploading = false;
        this.successMessage = 'Configuration YAML mise à jour avec succès!';
        this.configFile = null;
        this.configFileName = '';
        this.checkConfigStatus();

        setTimeout(() => this.successMessage = '', 3000);
      },
      error: (err) => {
        this.isUploading = false;
        this.errorMessage = 'Erreur: ' + (err.error?.error || err.message);
      }
    });
  }
}
