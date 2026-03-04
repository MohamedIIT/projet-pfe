import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';

export interface JobStatus {
  id: string;
  name: string;
  status: string;
  progressPercent: number;
  errorMessage?: string;
}

export interface CellDiff {
  id: number;
  sheetName: string;
  rowKey: string;
  columnName: string;
  diffType: string;
  sourceValue: string;
  targetValue: string;
  severity: string;
}

export interface PageableResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
}

export interface SheetSummary {
  id: number;
  sheetName: string;
  totalRowsSource: number;
  totalRowsTarget: number;
  coverageRate: number;
  mismatchCount: number;
  missingLeftCount: number;
  missingRightCount: number;
}

@Injectable({
  providedIn: 'root'
})
export class ApiService {
  private readonly BASE_URL = 'http://localhost:8080/api/v1/jobs';

  constructor(private http: HttpClient) { }

  startComparison(sourceFile: File, targetFile: File, jobName?: string): Observable<any> {
    const formData = new FormData();
    formData.append('sourceFile', sourceFile);
    formData.append('targetFile', targetFile);
    if (jobName) {
      formData.append('jobName', jobName);
    }
    return this.http.post(`${this.BASE_URL}/compare`, formData);
  }

  getGlobalConfigStatus(): Observable<any> {
    return this.http.get<any>('http://localhost:8080/api/v1/config/yaml/status');
  }

  uploadGlobalConfig(configFile: File): Observable<any> {
    const formData = new FormData();
    formData.append('configFile', configFile);
    return this.http.post('http://localhost:8080/api/v1/config/yaml', formData);
  }

  getJobStatus(jobId: string): Observable<JobStatus> {
    return this.http.get<JobStatus>(`${this.BASE_URL}/${jobId}/status`);
  }

  getJobSummary(jobId: string): Observable<SheetSummary[]> {
    return this.http.get<SheetSummary[]>(`${this.BASE_URL}/${jobId}/summary`);
  }

  getJobDiffs(jobId: string, sheetName: string, page = 0, size = 100, diffType?: string): Observable<PageableResponse<CellDiff>> {
    let url = `${this.BASE_URL}/${jobId}/diffs?sheetName=${sheetName}&page=${page}&size=${size}`;
    if (diffType) {
      url += `&diffType=${diffType}`;
    }
    return this.http.get<PageableResponse<CellDiff>>(url);
  }

  getAllJobs(): Observable<JobStatus[]> {
    return this.http.get<JobStatus[]>(this.BASE_URL);
  }

  getSystemStats(): Observable<{ total: number, successRate: number }> {
    return this.getAllJobs().pipe(
      map(jobs => {
        const total = jobs.length;
        const successCount = jobs.filter(j => j.status === 'COMPLETED' || j.status === 'WARNING_COVERAGE_NOT_MET').length;
        const successRate = total === 0 ? 0 : Math.round((successCount / total) * 100);
        return { total, successRate };
      })
    );
  }

  downloadHtmlReport(jobId: string): Observable<Blob> {
    return this.http.get(`${this.BASE_URL}/${jobId}/report/html`, { responseType: 'blob' });
  }

  downloadPdfReport(jobId: string): Observable<Blob> {
    return this.http.get(`${this.BASE_URL}/${jobId}/report/pdf`, { responseType: 'blob' });
  }
}
