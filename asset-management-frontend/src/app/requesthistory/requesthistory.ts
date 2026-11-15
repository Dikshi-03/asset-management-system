import { CommonModule } from '@angular/common';
import { Component, OnInit, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';

import { HardwareRequestService } from '../services/hardware-request';

@Component({
  selector: 'app-requesthistory',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './requesthistory.html',
  styleUrls: ['./requesthistory.css']
})
export class RequestHistoryComponent implements OnInit {

  request = signal<any>(null);
  loading = signal(true);
  notFound = signal(false);
  actionInProgress = signal(false);

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private hardwareRequestService: HardwareRequestService
  ) {}

  ngOnInit(): void {

    this.route.paramMap.subscribe(params => {

      const id = Number(params.get('id'));

      if (!id) {
        this.loading.set(false);
        this.notFound.set(true);
        this.request.set(null);
        return;
      }

      this.loadRequest(id);

    });

  }

  loadRequest(id: number): void {

    this.request.set(null);
    this.notFound.set(false);
    this.loading.set(true);

    this.hardwareRequestService.getRequestById(id).subscribe({

      next: (data: any) => {

        if (!data) {
          this.notFound.set(true);
          this.request.set(null);
        } else {
          this.request.set(data);
        }

        this.loading.set(false);

      },

      error: (err) => {

        console.error('GET ERROR:', err);

        this.loading.set(false);
        this.notFound.set(true);
        this.request.set(null);

      }

    });

  }

  approveRequest(): void {

    const current = this.request();

    if (!current || this.actionInProgress()) {
      return;
    }

    if (!confirm('Approve this request?')) {
      return;
    }

    this.actionInProgress.set(true);

    this.hardwareRequestService.approveRequest(current.requestId).subscribe({

      next: (data: any) => {

        this.request.set(data);
        this.actionInProgress.set(false);
        alert('Request Approved Successfully');

      },

      error: (err) => {

        console.error('APPROVE ERROR:', err);
        this.actionInProgress.set(false);

        const serverMessage = err?.error?.message;
        alert(serverMessage ? `Approval Failed: ${serverMessage}` : 'Approval Failed');

      }

    });

  }

  cancelRequest(): void {

    const current = this.request();

    if (!current || this.actionInProgress()) {
      return;
    }

    if (!confirm('Cancel this request?')) {
      return;
    }

    this.actionInProgress.set(true);

    this.hardwareRequestService.cancelRequest(current.requestId).subscribe({

      next: (data: any) => {

        this.request.set(data);
        this.actionInProgress.set(false);
        alert('Request Cancelled Successfully');

      },

      error: (err) => {

        console.error('CANCEL ERROR:', err);
        this.actionInProgress.set(false);

        const serverMessage = err?.error?.message;
        alert(serverMessage ? `Cancellation Failed: ${serverMessage}` : 'Cancellation Failed');

      }

    });

  }

  back(): void {

    this.router.navigate(['/history']);

  }

}