import { CommonModule } from '@angular/common';
import {
  Component,
  ElementRef,
  OnInit,
  ViewChild
} from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { Router } from '@angular/router';
import { HttpClient } from '@angular/common/http';

import Swal from 'sweetalert2';

import { HardwareRequestService } from '../services/hardware-request';
import { AssetService } from '../services/asset.service';

// =========================================================
// BULK REQUEST INTERFACES
// =========================================================

interface BulkRequestRow {
  requestNo: string;
  requestType: string;
  assetName: string;
  assetCode: string;
  brand: string;
  model: string;
  version: string;
  category: string;
  serialNumber: string;
  location: string;
  submittedBy: string;
  assignedTo: string;
  assetStatus: string;
  requestStatus: string;
  rowNumber: number;
}

interface BulkValidationErrorRequest {
  rowNumber: number;
  field: string;
  message: string;
}

interface BulkRequestValidationResult {
  totalRows: number;
  validRows: number;
  invalidRows: number;
  rows: BulkRequestRow[];
  errors: BulkValidationErrorRequest[];
}

@Component({
  selector: 'app-request-form',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule
  ],
  templateUrl: './request-form.html',
  styleUrl: './request-form.css'
})
export class RequestForm implements OnInit {

  // =========================================================
  // FILE INPUT REFERENCE
  // Added so browser file input can also be cleared
  // =========================================================

  @ViewChild('bulkFileInput')
  bulkFileInput!: ElementRef<HTMLInputElement>;

  // =========================================================
  // ASSETS
  // =========================================================

  assets: any[] = [];

  selectedAssetCode: any = '';

  // =========================================================
  // BULK REQUEST UPLOAD
  // =========================================================

  bulkUploadUrl =
    'http://localhost:8080/api/hardware-requests/bulk-upload';

  bulkTemplateUrl =
    'http://localhost:8080/api/hardware-requests/bulk-template';

  showBulkUpload = false;

  selectedFile: File | null = null;

  bulkLoading = false;

  bulkResult: BulkRequestValidationResult | null = null;

  // =========================================================
  // SINGLE REQUEST
  // =========================================================

  request = {

    requestNo: '',
    requestType: '',

    assetName: '',
    assetCode: '',
    assetType: '',
    brand: '',
    model: '',
    version: '',
    category: '',
    serialNumber: '',
    location: '',

    submittedBy: '',
    assignedTo: '',

    comments: '',

    assetStatus: '',
    requestStatus: 'PENDING'

  };

  // =========================================================
  // CONSTRUCTOR
  // =========================================================

  constructor(
    private hardwareRequestService: HardwareRequestService,
    private assetService: AssetService,
    private router: Router,
    private http: HttpClient
  ) {}

  // =========================================================
  // ON INIT
  // =========================================================

  ngOnInit(): void {

    this.loadAssets();

  }

  // =========================================================
  // OPEN HISTORY
  // =========================================================

  openHistory(): void {

    this.router.navigate(['/history']);

  }

  // =========================================================
  // OPEN ASSETS
  // =========================================================

  openAssets(): void {

    this.router.navigate(['/assets']);

  }

  // =========================================================
  // LOAD ASSETS
  // =========================================================

  loadAssets(): void {

    this.assetService.getAllAssets().subscribe({

      next: (data: any[]) => {

        this.assets = data;

      },

      error: (err) => {

        console.error(err);

        Swal.fire({
          icon: 'error',
          title: 'Error',
          text: 'Unable to load assets.',
          confirmButtonColor: '#2563eb'
        });

      }

    });

  }

  // =========================================================
  // ASSET SELECT
  // =========================================================

  onAssetSelect(): void {

    const asset = this.assets.find(
      a => a.assetId == this.selectedAssetCode
    );

    if (!asset) {

      return;

    }

    this.request.assetName = asset.assetName;

    this.request.assetCode = asset.assetId;

    this.request.assetType = asset.assetType;

    this.request.brand = asset.brand;

    this.request.model = asset.model;

    this.request.version = '';

    this.request.category = asset.category;

    this.request.serialNumber = asset.serialNumber;

    this.request.location = asset.location;

    this.request.assetStatus = asset.status;

  }

  // =========================================================
  // SAVE INDIVIDUAL REQUEST
  // =========================================================

  saveRequest(form: NgForm): void {

    if (form.invalid) {

      form.control.markAllAsTouched();

      Swal.fire({
        icon: 'warning',
        title: 'Incomplete Form',
        text: 'Please fill in all required fields before submitting.',
        confirmButtonColor: '#f59e0b'
      });

      return;

    }

    this.hardwareRequestService
      .saveRequest(this.request)
      .subscribe({

        next: () => {

          Swal.fire({
            icon: 'success',
            title: 'Success',
            text: 'Hardware request submitted successfully!',
            confirmButtonColor: '#2563eb'
          });

          this.clearForm();

          form.resetForm();

          this.loadAssets();

        },

        error: (err) => {

          console.error(err);

          Swal.fire({
            icon: 'error',
            title: 'Submission Failed',
            text: 'Failed to submit the hardware request.',
            confirmButtonColor: '#ef4444'
          });

        }

      });

  }

  // =========================================================
  // CANCEL INDIVIDUAL REQUEST
  // =========================================================

  cancel(): void {

    Swal.fire({

      title: 'Cancel Request?',

      text: 'All entered data will be cleared.',

      icon: 'question',

      showCancelButton: true,

      confirmButtonText: 'Yes, Clear',

      cancelButtonText: 'Continue Editing',

      confirmButtonColor: '#2563eb',

      cancelButtonColor: '#6b7280'

    }).then((result) => {

      if (result.isConfirmed) {

        this.clearForm();

      }

    });

  }

  // =========================================================
  // CLEAR INDIVIDUAL FORM
  // =========================================================

  clearForm(): void {

    this.selectedAssetCode = '';

    this.request = {

      requestNo: '',
      requestType: '',

      assetName: '',
      assetCode: '',
      assetType: '',
      brand: '',
      model: '',
      version: '',
      category: '',
      serialNumber: '',
      location: '',

      submittedBy: '',
      assignedTo: '',

      comments: '',

      assetStatus: '',
      requestStatus: 'PENDING'

    };

  }

  // =========================================================
  // BULK UPLOAD - OPEN
  // =========================================================

  openBulkUpload(): void {

    this.showBulkUpload = true;

    this.selectedFile = null;

    this.bulkResult = null;

    this.bulkLoading = false;

    this.clearBulkFileInput();

  }

  // =========================================================
  // BULK UPLOAD - CLOSE
  // =========================================================

  closeBulkUpload(): void {

    if (this.bulkLoading) {

      return;

    }

    this.showBulkUpload = false;

    this.selectedFile = null;

    this.bulkResult = null;

    this.bulkLoading = false;

    this.clearBulkFileInput();

  }

  // =========================================================
  // BULK FILE SELECT
  // =========================================================

  onFileSelected(event: Event): void {

    const input =
      event.target as HTMLInputElement;

    if (!input.files || input.files.length === 0) {

      this.selectedFile = null;

      return;

    }

    const file = input.files[0];

    const fileName =
      file.name.toLowerCase();

    const allowedExtensions = [
      '.csv',
      '.xls',
      '.xlsx'
    ];

    const validExtension =
      allowedExtensions.some(
        extension => fileName.endsWith(extension)
      );

    if (!validExtension) {

      this.selectedFile = null;

      input.value = '';

      Swal.fire({
        icon: 'error',
        title: 'Invalid File',
        text: 'Please select a CSV, XLS, or XLSX file.',
        confirmButtonColor: '#ef4444'
      });

      return;

    }

    this.selectedFile = file;

    this.bulkResult = null;

  }

  // =========================================================
  // DOWNLOAD BULK REQUEST TEMPLATE
  // =========================================================

  downloadBulkTemplate(): void {

    this.http.get(
      this.bulkTemplateUrl,
      {
        responseType: 'blob'
      }
    ).subscribe({

      next: (blob) => {

        const url =
          window.URL.createObjectURL(blob);

        const link =
          document.createElement('a');

        link.href = url;

        link.download =
          'hardware-request-bulk-template.xlsx';

        document.body.appendChild(link);

        link.click();

        document.body.removeChild(link);

        window.URL.revokeObjectURL(url);

      },

      error: (err) => {

        console.error(err);

        Swal.fire({
          icon: 'error',
          title: 'Download Failed',
          text: 'Unable to download the request template.',
          confirmButtonColor: '#ef4444'
        });

      }

    });

  }

  // =========================================================
  // BULK UPLOAD REQUESTS
  // =========================================================

  uploadBulkRequests(): void {

    // -------------------------------------------------------
    // CHECK FILE
    // -------------------------------------------------------

    if (!this.selectedFile) {

      Swal.fire({
        icon: 'warning',
        title: 'Select a File',
        text: 'Please select a CSV or Excel file first.',
        confirmButtonColor: '#2563eb'
      });

      return;

    }

    // -------------------------------------------------------
    // START UPLOAD
    // -------------------------------------------------------

    this.bulkLoading = true;

    this.bulkResult = null;

    const fileToUpload =
      this.selectedFile;

    const formData =
      new FormData();

    formData.append(
      'file',
      fileToUpload
    );

    // -------------------------------------------------------
    // HTTP UPLOAD
    // -------------------------------------------------------

    this.http.post<any>(
      this.bulkUploadUrl,
      formData
    ).subscribe({

      // =====================================================
      // SUCCESS
      // =====================================================

      next: (result) => {

        console.log(
          'Bulk upload successful:',
          result
        );

        // IMPORTANT:
        // Stop the Uploading state.
        this.bulkLoading = false;

        // Store backend result.
        this.bulkResult = {

          totalRows:
            result.totalRows || 0,

          validRows:
            result.validRows || 0,

          invalidRows:
            result.invalidRows || 0,

          rows:
            result.rows || [],

          errors:
            result.errors || []

        };

        // ---------------------------------------------------
        // CLEAR ANGULAR FILE STATE
        // ---------------------------------------------------

        this.selectedFile = null;

        // ---------------------------------------------------
        // CLEAR ACTUAL BROWSER FILE INPUT
        // ---------------------------------------------------

        this.clearBulkFileInput();

        // ---------------------------------------------------
        // REFRESH ASSETS
        // ---------------------------------------------------

        this.loadAssets();

        // ---------------------------------------------------
        // EXTRA UI SAFETY
        // ---------------------------------------------------

        setTimeout(() => {

          this.bulkLoading = false;

          this.selectedFile = null;

          this.clearBulkFileInput();

        }, 0);

        // ---------------------------------------------------
        // SUCCESS POPUP
        // ---------------------------------------------------

        Swal.fire({

          icon: 'success',

          title: 'Bulk Upload Successful',

          text:
            `${result.savedRows || result.validRows || 0} hardware requests were submitted successfully.`,

          confirmButtonColor: '#2563eb'

        });

      },

      // =====================================================
      // ERROR
      // =====================================================

      error: (err) => {

        console.error(
          'Bulk upload error:',
          err
        );

        // IMPORTANT:
        // Never leave the button stuck on Uploading.
        this.bulkLoading = false;

        // ---------------------------------------------------
        // VALIDATION ERROR
        // ---------------------------------------------------

        if (
          err?.error &&
          (
            err.error.errors ||
            err.error.totalRows !== undefined
          )
        ) {

          const result =
            err.error as BulkRequestValidationResult;

          this.bulkResult = {

            totalRows:
              result.totalRows || 0,

            validRows:
              result.validRows || 0,

            invalidRows:
              result.invalidRows || 0,

            rows:
              result.rows || [],

            errors:
              result.errors || []

          };

          const affectedRows =
            result.invalidRows ||
            result.errors?.length ||
            0;

          Swal.fire({

            icon: 'error',

            title: 'Validation Failed',

            text:
              `${affectedRows} of ${result.totalRows || 0} rows contain errors. No requests were saved.`,

            confirmButtonColor: '#ef4444'

          });

          return;

        }

        // ---------------------------------------------------
        // SERVER / FILE ERROR
        // ---------------------------------------------------

        const message =
          err?.error?.message ||
          'Unable to process the uploaded file.';

        Swal.fire({

          icon: 'error',

          title: 'Bulk Upload Failed',

          text: message,

          confirmButtonColor: '#ef4444'

        });

      },

      // =====================================================
      // COMPLETE
      // =====================================================

      complete: () => {

        // Final safety check.
        // This guarantees the button doesn't remain
        // stuck on "Uploading..." after HTTP completes.

        this.bulkLoading = false;

      }

    });

  }

  // =========================================================
  // RESET BULK UPLOAD
  // =========================================================

  resetBulkUpload(): void {

    if (this.bulkLoading) {

      return;

    }

    this.selectedFile = null;

    this.bulkResult = null;

    this.bulkLoading = false;

    this.clearBulkFileInput();

  }

  // =========================================================
  // CLEAR ACTUAL BROWSER FILE INPUT
  // =========================================================

  private clearBulkFileInput(): void {

    if (this.bulkFileInput) {

      this.bulkFileInput.nativeElement.value = '';

    }

  }

}