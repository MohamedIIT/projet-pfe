import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { ApiService } from '../../services/api.service';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-upload',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './upload.component.html',
  styleUrls: ['./upload.component.scss']
})
export class UploadComponent {
  sourceFile: File | null = null;
  targetFile: File | null = null;
  sourceFileName: string = '';
  targetFileName: string = '';
  jobName: string = '';
  isUploading = false;
  errorMessage = '';

  constructor(private apiService: ApiService, private router: Router) { }

  onFileSelected(event: any, type: 'source' | 'target' | 'config') {
    const file = event.target.files[0];
    if (file) {
      if (type === 'source') {
        this.sourceFile = file;
        this.sourceFileName = file.name;
      }
      else if (type === 'target') {
        this.targetFile = file;
        this.targetFileName = file.name;
      }
    }
  }

  onSubmit() {
    if (!this.sourceFile || !this.targetFile) {
      this.errorMessage = 'Please select both source and target files.';
      return;
    }

    this.isUploading = true;
    this.errorMessage = '';

    this.apiService.startComparison(this.sourceFile, this.targetFile, this.jobName)
      .subscribe({
        next: (res) => {
          this.isUploading = false;
          this.router.navigate(['/jobs', res.jobId, 'progress']);
        },
        error: (err) => {
          this.isUploading = false;
          this.errorMessage = 'Failed to start comparison job. ' + (err.message || '');
          console.error(err);
        }
      });
  }
}
