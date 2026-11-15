import { CommonModule } from '@angular/common';
import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import Swal from 'sweetalert2';

interface BulkAssetRow {
  assetCode: string;
  assetName: string;
  assetType: string;
  brand: string;
  category: string;
  location: string;
  model: string;
  serialNumber: string;
  version: string;
  rowNumber: number;
}

interface BulkValidationError {
  rowNumber: number;
  field: string;
  message: string;
}

interface BulkValidationResult {
  totalRows: number;
  validRows: number;
  invalidRows: number;
  rows: BulkAssetRow[];
  errors: BulkValidationError[];
}

@Component({
  selector: 'app-assets',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule
  ],
  templateUrl: './assets.html',
  styleUrl: './assets.css'
})
export class Assets implements OnInit {

  // =========================================================
  // API URLS
  // =========================================================

  apiUrl =
    'http://localhost:8080/api/assets';

  bulkUploadUrl =
    'http://localhost:8080/api/requests/bulk/upload';

  bulkSaveUrl =
    'http://localhost:8080/api/requests/bulk/save';

  // =========================================================
  // ASSETS
  // =========================================================

  assets: any[] = [];

  allAssets: any[] = [];

  searchText = '';

  showForm = false;

  // =========================================================
  // BULK UPLOAD
  // =========================================================

  showBulkUpload = false;

  selectedFile: File | null = null;

  /**
   * True while validation endpoint is running.
   */
  bulkLoading = false;

  /**
   * True while save endpoint is running.
   *
   * IMPORTANT:
   * Saving now happens automatically after successful
   * validation.
   */
  bulkSaving = false;

  /**
   * Backend validation result.
   *
   * This contains the rows that will be sent to /save.
   */
  bulkResult: BulkValidationResult | null = null;

  // =========================================================
  // SINGLE ASSET
  // =========================================================

  asset = {
    assetCode: '',
    assetName: '',
    assetType: '',
    category: '',
    brand: '',
    model: '',
    serialNumber: '',
    location: '',
    status: 'AVAILABLE'
  };

  isEdit = false;

  editId = 0;

  // =========================================================
  // CONSTRUCTOR
  // =========================================================

  constructor(
    private http: HttpClient,
    private cdr: ChangeDetectorRef
  ) {}

  // =========================================================
  // INIT
  // =========================================================

  ngOnInit(): void {

    this.loadAssets();

  }

  // =========================================================
  // LOAD ASSETS
  // =========================================================

  loadAssets(): void {

    this.http.get<any[]>(
      this.apiUrl
    ).subscribe({

      next: (data) => {

        this.allAssets = data;

        this.assets = data;

        this.cdr.detectChanges();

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
  // SEARCH
  // =========================================================

  searchAssets(): void {

    const value =
      this.searchText
        .toLowerCase()
        .trim();

    if (!value) {

      this.assets = [
        ...this.allAssets
      ];

      return;

    }

    this.assets =
      this.allAssets.filter(a =>

        (a.assetCode || '')
          .toLowerCase()
          .includes(value) ||

        (a.assetName || '')
          .toLowerCase()
          .includes(value) ||

        (a.assetType || '')
          .toLowerCase()
          .includes(value) ||

        (a.category || '')
          .toLowerCase()
          .includes(value) ||

        (a.brand || '')
          .toLowerCase()
          .includes(value) ||

        (a.model || '')
          .toLowerCase()
          .includes(value) ||

        (a.serialNumber || '')
          .toLowerCase()
          .includes(value) ||

        (a.location || '')
          .toLowerCase()
          .includes(value) ||

        (a.status || '')
          .toLowerCase()
          .includes(value)

      );

  }

  // =========================================================
  // SAVE / UPDATE SINGLE ASSET
  // =========================================================

  saveAsset(): void {

    if (this.isEdit) {

      this.http.put(
        `${this.apiUrl}/${this.editId}`,
        this.asset
      ).subscribe({

        next: () => {

          Swal.fire({
            icon: 'success',
            title: 'Success',
            text: 'Asset updated successfully!',
            confirmButtonColor: '#2563eb'
          });

          this.cancel();

          this.loadAssets();

        },

        error: (err) => {

          console.error(err);

          Swal.fire({
            icon: 'error',
            title: 'Update Failed',
            text: 'Unable to update the asset.',
            confirmButtonColor: '#ef4444'
          });

        }

      });

    } else {

      this.http.post(
        this.apiUrl,
        this.asset
      ).subscribe({

        next: () => {

          Swal.fire({
            icon: 'success',
            title: 'Success',
            text: 'Asset added successfully!',
            confirmButtonColor: '#2563eb'
          });

          this.loadAssets();

          this.cancel();

        },

        error: (err) => {

          console.error(err);

          Swal.fire({
            icon: 'error',
            title: 'Save Failed',
            text: 'Unable to save the asset.',
            confirmButtonColor: '#ef4444'
          });

        }

      });

    }

  }

  // =========================================================
  // EDIT
  // =========================================================

  edit(asset: any): void {

    this.showForm = true;

    this.isEdit = true;

    this.editId = asset.assetId;

    this.asset = {

      assetCode: asset.assetCode,

      assetName: asset.assetName,

      assetType: asset.assetType,

      category: asset.category,

      brand: asset.brand,

      model: asset.model,

      serialNumber: asset.serialNumber,

      location: asset.location,

      status: asset.status

    };

    window.scrollTo({
      top: 0,
      behavior: 'smooth'
    });

  }

  // =========================================================
  // DELETE
  // =========================================================

  delete(id: number): void {

    Swal.fire({

      title: 'Delete Asset?',

      text: 'This action cannot be undone.',

      icon: 'warning',

      showCancelButton: true,

      confirmButtonColor: '#ef4444',

      cancelButtonColor: '#6b7280',

      confirmButtonText: 'Delete',

      cancelButtonText: 'Cancel'

    }).then((result) => {

      if (result.isConfirmed) {

        this.http.delete(
          `${this.apiUrl}/${id}`
        ).subscribe({

          next: () => {

            Swal.fire({
              icon: 'success',
              title: 'Deleted',
              text: 'Asset deleted successfully!',
              confirmButtonColor: '#2563eb'
            });

            this.loadAssets();

          },

          error: (err) => {

            console.error(err);

            Swal.fire({
              icon: 'error',
              title: 'Delete Failed',
              text: 'Unable to delete the asset.',
              confirmButtonColor: '#ef4444'
            });

          }

        });

      }

    });

  }

  // =========================================================
  // BULK UPLOAD - OPEN
  // =========================================================

  openBulkUpload(): void {

    this.showBulkUpload = true;

    this.selectedFile = null;

    this.bulkResult = null;

    this.bulkLoading = false;

    this.bulkSaving = false;

  }

  // =========================================================
  // BULK UPLOAD - CLOSE
  // =========================================================

  closeBulkUpload(): void {

    /*
     * Do not allow closing while validation or
     * automatic database save is running.
     */
    if (
      this.bulkLoading ||
      this.bulkSaving
    ) {

      return;

    }

    this.showBulkUpload = false;

    this.selectedFile = null;

    this.bulkResult = null;

    this.bulkLoading = false;

    this.bulkSaving = false;

  }

  // =========================================================
  // FILE SELECT
  // =========================================================

  onFileSelected(event: Event): void {

    const input =
      event.target as HTMLInputElement;

    if (
      !input.files ||
      input.files.length === 0
    ) {

      this.selectedFile = null;

      return;

    }

    const file =
      input.files[0];

    const fileName =
      file.name.toLowerCase();

    const allowedExtensions = [
      '.csv',
      '.xls',
      '.xlsx'
    ];

    const validExtension =
      allowedExtensions.some(
        extension =>
          fileName.endsWith(extension)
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

    /*
     * New file means old validation result
     * must not be reused.
     */
    this.selectedFile = file;

    this.bulkResult = null;

  }

  // =========================================================
  // VALIDATE BULK FILE
  // =========================================================
  //
  // FLOW:
  //
  // 1. Send file to /upload
  // 2. Backend validates file
  // 3. Receive validation result
  // 4. If validation fails -> STOP
  // 5. If validation succeeds -> AUTOMATICALLY SAVE
  //
  // There is NO Save button required.
  // =========================================================

  validateBulkFile(): void {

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
    // PREVENT DUPLICATE REQUESTS
    // -------------------------------------------------------

    if (
      this.bulkLoading ||
      this.bulkSaving
    ) {

      return;

    }

    // -------------------------------------------------------
    // START VALIDATION
    // -------------------------------------------------------

    this.bulkLoading = true;

    this.bulkResult = null;

    const formData =
      new FormData();

    formData.append(
      'file',
      this.selectedFile
    );

    console.log(
      'Starting bulk asset validation...'
    );

    // -------------------------------------------------------
    // CALL VALIDATION ENDPOINT
    // -------------------------------------------------------

    this.http.post<BulkValidationResult>(
      this.bulkUploadUrl,
      formData
    ).subscribe({

      // =====================================================
      // VALIDATION SUCCESS
      // =====================================================

      next: (result) => {

        console.log(
          'Bulk validation response:',
          result
        );

        /*
         * Stop validation loading.
         */
        this.bulkLoading = false;

        /*
         * Preserve the COMPLETE backend result.
         *
         * Especially important:
         * result.rows must be preserved because
         * /save needs those rows.
         */
        this.bulkResult = {

          totalRows:
            result?.totalRows || 0,

          validRows:
            result?.validRows || 0,

          invalidRows:
            result?.invalidRows || 0,

          rows:
            result?.rows || [],

          errors:
            result?.errors || []

        };

        // ===================================================
        // DETERMINE WHETHER VALIDATION PASSED
        // ===================================================

        const validationPassed =
          this.bulkResult.errors.length === 0 &&
          this.bulkResult.invalidRows === 0 &&
          this.bulkResult.validRows ===
            this.bulkResult.totalRows &&
          this.bulkResult.totalRows > 0;

        // ===================================================
        // VALIDATION FAILED
        // ===================================================

        if (!validationPassed) {

          const affectedRows =
            this.bulkResult.invalidRows ||
            this.bulkResult.errors.length ||
            0;

          console.log(
            'Validation failed. Save will NOT be called.'
          );

          Swal.fire({

            icon: 'error',

            title: 'Validation Failed',

            text:
              `${affectedRows} of ` +
              `${this.bulkResult.totalRows} rows contain errors. ` +
              `No assets were saved.`,

            confirmButtonColor: '#ef4444'

          });

          return;

        }

        // ===================================================
        // VALIDATION PASSED
        // ===================================================

        console.log(
          'Validation successful.'
        );

        console.log(
          'Automatically starting database save...'
        );

        /*
         * IMPORTANT:
         *
         * Do NOT wait for a Save button.
         *
         * Immediately call the save endpoint.
         */
        this.autoSaveBulkAssets();

      },

      // =====================================================
      // VALIDATION HTTP ERROR
      // =====================================================

      error: (err) => {

        console.error(
          'Bulk validation error:',
          err
        );

        this.bulkLoading = false;

        // ---------------------------------------------------
        // BACKEND VALIDATION RESULT
        // ---------------------------------------------------

        if (
          err?.error &&
          (
            err.error.errors ||
            err.error.totalRows !== undefined
          )
        ) {

          const result =
            err.error as BulkValidationResult;

          this.bulkResult = {

            totalRows:
              result?.totalRows || 0,

            validRows:
              result?.validRows || 0,

            invalidRows:
              result?.invalidRows || 0,

            rows:
              result?.rows || [],

            errors:
              result?.errors || []

          };

          const affectedRows =
            this.bulkResult.invalidRows ||
            this.bulkResult.errors.length ||
            0;

          Swal.fire({

            icon: 'error',

            title: 'Validation Failed',

            text:
              `${affectedRows} of ` +
              `${this.bulkResult.totalRows} rows contain errors. ` +
              `No assets were saved.`,

            confirmButtonColor: '#ef4444'

          });

          return;

        }

        // ---------------------------------------------------
        // SERVER / FILE ERROR
        // ---------------------------------------------------

        Swal.fire({

          icon: 'error',

          title: 'Upload Failed',

          text:
            err?.error?.message ||
            'Unable to process the uploaded file.',

          confirmButtonColor: '#ef4444'

        });

      },

      // =====================================================
      // COMPLETE
      // =====================================================

      complete: () => {

        this.bulkLoading = false;

      }

    });

  }

  // =========================================================
  // AUTOMATIC SAVE AFTER VALIDATION
  // =========================================================
  //
  // THIS METHOD IS CALLED AUTOMATICALLY FROM
  // validateBulkFile() AFTER VALIDATION PASSES.
  //
  // USER DOES NOT HAVE TO CLICK SAVE.
  // =========================================================

  autoSaveBulkAssets(): void {

    // -------------------------------------------------------
    // CHECK VALIDATION RESULT
    // -------------------------------------------------------

    if (!this.bulkResult) {

      console.error(
        'Automatic save cancelled: no validation result.'
      );

      return;

    }

    // -------------------------------------------------------
    // FINAL SAFETY CHECK
    // -------------------------------------------------------

    const hasErrors =
      this.bulkResult.errors.length > 0;

    const hasInvalidRows =
      this.bulkResult.invalidRows > 0;

    const rowCountMismatch =
      this.bulkResult.validRows !==
      this.bulkResult.totalRows;

    const hasNoRows =
      this.bulkResult.totalRows === 0;

    const hasNoParsedRows =
      this.bulkResult.rows.length === 0;

    if (
      hasErrors ||
      hasInvalidRows ||
      rowCountMismatch ||
      hasNoRows ||
      hasNoParsedRows
    ) {

      console.error(
        'Automatic save blocked because validation is not valid.',
        this.bulkResult
      );

      return;

    }

    // -------------------------------------------------------
    // PREVENT DOUBLE SAVE
    // -------------------------------------------------------

    if (this.bulkSaving) {

      return;

    }

    // -------------------------------------------------------
    // START DATABASE SAVE
    // -------------------------------------------------------

    this.bulkSaving = true;

    console.log(
      'POST:',
      this.bulkSaveUrl
    );

    console.log(
      'Validated bulk result being sent to save endpoint:',
      this.bulkResult
    );

    // =======================================================
    // CALL SAVE ENDPOINT
    // =======================================================

    this.http.post<any[]>(
      this.bulkSaveUrl,
      this.bulkResult
    ).subscribe({

      // =====================================================
      // SAVE SUCCESS
      // =====================================================

      next: (savedAssets) => {

        console.log(
          'Bulk assets saved successfully:',
          savedAssets
        );

        this.bulkSaving = false;

        const savedCount =
          Array.isArray(savedAssets)
            ? savedAssets.length
            : this.bulkResult?.validRows || 0;

        Swal.fire({

          icon: 'success',

          title: 'Bulk Upload Successful',

          text:
            `${savedCount} assets were saved successfully.`,

          confirmButtonColor: '#2563eb'

        }).then(() => {

          // -------------------------------------------------
          // CLOSE BULK WINDOW
          // -------------------------------------------------

          this.closeBulkUpload();

          // -------------------------------------------------
          // RELOAD DATABASE DATA
          // -------------------------------------------------

          this.loadAssets();

        });

      },

      // =====================================================
      // SAVE ERROR
      // =====================================================

      error: (err) => {

        console.error(
          'Automatic bulk save failed:',
          err
        );

        this.bulkSaving = false;

        const message =
          err?.error?.message ||
          'Unable to save the validated assets. No assets were saved.';

        Swal.fire({

          icon: 'error',

          title: 'Bulk Save Failed',

          text: message,

          confirmButtonColor: '#ef4444'

        });

      },

      // =====================================================
      // SAVE COMPLETE
      // =====================================================

      complete: () => {

        this.bulkSaving = false;

      }

    });

  }

  // =========================================================
  // RESET BULK UPLOAD
  // =========================================================

  resetBulkUpload(): void {

    if (
      this.bulkLoading ||
      this.bulkSaving
    ) {

      return;

    }

    this.selectedFile = null;

    this.bulkResult = null;

    this.bulkLoading = false;

    this.bulkSaving = false;

  }

  // =========================================================
  // CANCEL SINGLE ASSET FORM
  // =========================================================

  cancel(): void {

    this.showForm = false;

    this.isEdit = false;

    this.editId = 0;

    this.asset = {

      assetCode: '',

      assetName: '',

      assetType: '',

      category: '',

      brand: '',

      model: '',

      serialNumber: '',

      location: '',

      status: 'AVAILABLE'

    };

  }

}