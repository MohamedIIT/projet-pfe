import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { ApiService, JobStatus } from '../../services/api.service';
import { Subscription, interval } from 'rxjs';
import { switchMap } from 'rxjs/operators';

@Component({
  selector: 'app-job-progress',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './job-progress.component.html',
  styleUrls: ['./job-progress.component.scss']
})
export class JobProgressComponent implements OnInit, OnDestroy {
  jobId: string | null = null;
  jobStatus: JobStatus | null = null;
  pollingSub: Subscription | null = null;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private apiService: ApiService
  ) { }

  ngOnInit() {
    this.jobId = this.route.snapshot.paramMap.get('id');
    if (this.jobId) {
      this.startPolling();
    }
  }

  startPolling() {
    // Poll every 2 seconds
    this.pollingSub = interval(2000).pipe(
      switchMap(() => this.apiService.getJobStatus(this.jobId!))
    ).subscribe({
      next: (status) => {
        this.jobStatus = status;
        if (status.status === 'COMPLETED' || status.status === 'WARNING_COVERAGE_NOT_MET') {
          this.stopPolling();
          this.router.navigate(['/jobs', this.jobId, 'dashboard']);
        } else if (status.status === 'FAILED') {
          this.stopPolling();
        }
      },
      error: (err) => {
        console.error(err);
        this.jobStatus = {
          id: this.jobId || 'unknown',
          name: 'Unknown',
          status: 'FAILED',
          progressPercent: 0,
          errorMessage: 'Failed to retrieve job status. The job might have been deleted, or the server is unreachable.'
        };
        this.stopPolling();
      }
    });
  }

  stopPolling() {
    if (this.pollingSub) {
      this.pollingSub.unsubscribe();
    }
  }

  ngOnDestroy() {
    this.stopPolling();
  }
}
