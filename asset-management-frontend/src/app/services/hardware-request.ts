import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class HardwareRequestService {

  private apiUrl = 'http://localhost:8080/api/hardware-requests';

  constructor(private http: HttpClient) {}

  // ==========================
  // CREATE REQUEST
  // ==========================

  saveRequest(request: any): Observable<any> {

    return this.http.post<any>(this.apiUrl, request);

  }

  // ==========================
  // GET ALL REQUESTS
  // ==========================

  getAllRequests(): Observable<any[]> {

    return this.http.get<any[]>(this.apiUrl);

  }

  // ==========================
  // GET REQUEST BY ID
  // ==========================

  getRequestById(id: number): Observable<any> {

    return this.http.get<any>(`${this.apiUrl}/${id}`);

  }

  // ==========================
  // APPROVE REQUEST
  // ==========================

  approveRequest(id: number): Observable<any> {

    return this.http.put<any>(`${this.apiUrl}/${id}/approve`, {});

  }

  // ==========================
  // CANCEL REQUEST
  // ==========================

  cancelRequest(id: number): Observable<any> {

    return this.http.put<any>(`${this.apiUrl}/${id}/cancel`, {});

  }

}