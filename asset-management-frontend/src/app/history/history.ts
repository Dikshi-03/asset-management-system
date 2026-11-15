import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { HttpClient } from '@angular/common/http';

import { HardwareRequestService } from '../services/hardware-request';

@Component({
  selector: 'app-history',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule
  ],
  templateUrl: './history.html',
  styleUrls: ['./history.css']
})
export class HistoryComponent implements OnInit {

  requests: any[] = [];
  allRequests: any[] = [];

  searchText = '';

  role = localStorage.getItem('role');

  constructor(
    private hardwareRequestService: HardwareRequestService,
    private router: Router,
    private cdr: ChangeDetectorRef,
    private http: HttpClient
  ) {}

  ngOnInit(): void {
    this.loadHistory();
  }

  // ============================================================
  // LOAD REQUEST HISTORY
  // ============================================================

  loadHistory(): void {

    this.hardwareRequestService.getAllRequests().subscribe({

      next: (data: any[]) => {

        this.allRequests = data;
        this.requests = data;

        this.cdr.detectChanges();

      },

      error: (err) => {

        console.error(err);

        alert(
          'Unable to load request history.'
        );

      }

    });

  }

  // ============================================================
  // SEARCH REQUESTS
  // ============================================================

  searchRequests(): void {

    const value =
      this.searchText
        .toLowerCase()
        .trim();

    if (!value) {

      this.requests =
        [...this.allRequests];

      return;
    }

    this.requests =
      this.allRequests.filter(request =>

        (request.requestNo || '')
          .toLowerCase()
          .includes(value)

        ||

        (request.assetName || '')
          .toLowerCase()
          .includes(value)

        ||

        (request.brand || '')
          .toLowerCase()
          .includes(value)

        ||

        (request.category || '')
          .toLowerCase()
          .includes(value)

        ||

        (request.submittedBy || '')
          .toLowerCase()
          .includes(value)

        ||

        (request.assignedTo || '')
          .toLowerCase()
          .includes(value)

        ||

        (request.requestStatus || '')
          .toLowerCase()
          .includes(value)

      );

  }

  // ============================================================
  // DOWNLOAD BULK ASSET TEMPLATE
  // ============================================================

  downloadTemplate(): void {

    this.http.get(
      'http://localhost:8080/api/assets/bulk-template',
      {
        responseType: 'blob'
      }
    ).subscribe({

      next: (blob: Blob) => {

        const url =
          window.URL.createObjectURL(blob);

        const link =
          document.createElement('a');

        link.href = url;

        link.download =
          'bulk-asset-template.xlsx';

        document.body.appendChild(link);

        link.click();

        document.body.removeChild(link);

        window.URL.revokeObjectURL(url);

      },

      error: (err) => {

        console.error(
          'Bulk asset template download failed:',
          err
        );

        alert(
          'Unable to download the bulk asset template.'
        );

      }

    });

  }

  // ============================================================
  // VIEW REQUEST
  // ============================================================

  viewRequest(id: number): void {

    if (this.role !== 'ADMIN') {
      return;
    }

    this.router.navigate([
      '/history',
      id
    ]);

  }

}