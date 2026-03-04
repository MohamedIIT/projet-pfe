import { Component, OnInit, OnChanges, SimpleChanges, Input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ApiService, CellDiff } from '../../services/api.service';

@Component({
  selector: 'app-diff-table',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './diff-table.component.html',
  styleUrls: ['./diff-table.component.scss']
})
export class DiffTableComponent implements OnInit, OnChanges {
  @Input() jobId!: string;
  @Input() sheetName!: string;

  diffs: CellDiff[] = [];
  page = 0;
  size = 50;
  totalElements = 0;
  totalPages = 0;
  isLoading = false;
  diffTypeFilter = '';

  constructor(private apiService: ApiService) { }

  ngOnInit() {
    this.loadDiffs();
  }

  ngOnChanges(changes: SimpleChanges) {
    if (changes['sheetName'] && !changes['sheetName'].isFirstChange()) {
      this.page = 0;
      this.loadDiffs();
    }
  }

  loadDiffs() {
    this.isLoading = true;
    this.apiService.getJobDiffs(this.jobId, this.sheetName, this.page, this.size, this.diffTypeFilter)
      .subscribe({
        next: (res) => {
          this.diffs = res.content;
          this.totalElements = res.totalElements;
          this.totalPages = res.totalPages;
          this.isLoading = false;
        },
        error: (err) => {
          console.error(err);
          this.isLoading = false;
        }
      });
  }

  onFilterChange(event: any) {
    this.diffTypeFilter = event.target.value;
    this.page = 0; // Reset to page 0
    this.loadDiffs();
  }

  changePage(delta: number) {
    this.page += delta;
    if (this.page < 0) this.page = 0;
    if (this.page >= this.totalPages) this.page = this.totalPages - 1;
    this.loadDiffs();
  }
}
