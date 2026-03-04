import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute } from '@angular/router';
import { ApiService, JobStatus, CellDiff, SheetSummary } from '../../services/api.service';
import { AuthService } from '../../services/auth.service';
import { DiffTableComponent } from '../diff-table/diff-table.component';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, DiffTableComponent],
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.scss']
})
export class DashboardComponent implements OnInit {
  jobId!: string;
  jobStatus: JobStatus | null = null;
  sheetSummaries: SheetSummary[] = [];
  selectedSummary: SheetSummary | null = null;
  selectedSheet = ''; // Set dynamically once data loads
  userRole: string | null = null;

  constructor(
    private route: ActivatedRoute,
    private apiService: ApiService,
    private authService: AuthService
  ) { }

  ngOnInit() {
    this.authService.role$.subscribe(role => this.userRole = role);
    this.jobId = this.route.snapshot.paramMap.get('id')!;
    this.loadJobStatus();
    this.loadJobSummary();
  }

  loadJobStatus() {
    this.apiService.getJobStatus(this.jobId).subscribe((status) => {
      this.jobStatus = status;
    });
  }

  loadJobSummary() {
    this.apiService.getJobSummary(this.jobId).subscribe((summaries) => {
      this.sheetSummaries = summaries;
      if (summaries && summaries.length > 0) {
        this.selectSheet(summaries[0]);
      }
    });
  }

  selectSheet(summary: SheetSummary) {
    this.selectedSummary = summary;
    this.selectedSheet = summary.sheetName;
  }

  downloadHtmlReport() {
    this.apiService.downloadHtmlReport(this.jobId).subscribe(blob => {
      const url = window.URL.createObjectURL(blob);
      window.open(url, '_blank');
      // Intentionally not revoking object URL immediately so the new tab can load it
    });
  }

  downloadPdfReport() {
    this.apiService.downloadPdfReport(this.jobId).subscribe(blob => {
      const url = window.URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = `report-${this.jobId}.pdf`;
      document.body.appendChild(a);
      a.click();
      document.body.removeChild(a);
      window.URL.revokeObjectURL(url);
    });
  }
}
