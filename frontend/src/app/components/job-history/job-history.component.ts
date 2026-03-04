import { Component, OnInit } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { Router } from '@angular/router';
import { ApiService, JobStatus } from '../../services/api.service';

@Component({
  selector: 'app-job-history',
  standalone: true,
  imports: [CommonModule, DatePipe],
  templateUrl: './job-history.component.html',
  styleUrls: ['./job-history.component.scss']
})
export class JobHistoryComponent implements OnInit {
  jobs: JobStatus[] = [];
  loading = true;

  constructor(private apiService: ApiService, private router: Router) { }

  ngOnInit(): void {
    this.apiService.getAllJobs().subscribe({
      next: (data) => {
        this.jobs = data;
        this.loading = false;
      },
      error: () => this.loading = false
    });
  }

  viewDashboard(jobId: string) {
    this.router.navigate(['/jobs', jobId, 'dashboard']);
  }
}
