import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { DashboardService } from '../services/dashboard';

import {
  Chart,
  DoughnutController,
  BarController,
  ArcElement,
  BarElement,
  CategoryScale,
  LinearScale,
  Tooltip,
  Legend
} from 'chart.js';

Chart.register(
  DoughnutController,
  BarController,
  ArcElement,
  BarElement,
  CategoryScale,
  LinearScale,
  Tooltip,
  Legend
);

export interface DashboardSummary {
  totalAssets: number;
  availableAssets: number;
  assignedAssets: number;
  totalUsers: number;
  totalRequests: number;
  pendingRequests: number;
}

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './dashboard.html',
  styleUrls: ['./dashboard.css']
})
export class Dashboard implements OnInit {

  dashboard: DashboardSummary = {
    totalAssets: 0,
    availableAssets: 0,
    assignedAssets: 0,
    totalUsers: 0,
    totalRequests: 0,
    pendingRequests: 0
  };

  firstName = localStorage.getItem('firstName') || 'Administrator';

  assetChart?: Chart;
  requestChart?: Chart;

  constructor(
    private dashboardService: DashboardService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadDashboard();
  }

  loadDashboard(): void {

    this.dashboardService.getSummary().subscribe({

      next: (data: DashboardSummary) => {

        console.log('API Response:', data);

        this.dashboard = {
          totalAssets: data.totalAssets,
          availableAssets: data.availableAssets,
          assignedAssets: data.assignedAssets,
          totalUsers: data.totalUsers,
          totalRequests: data.totalRequests,
          pendingRequests: data.pendingRequests
        };

        console.log('Dashboard Object:', this.dashboard);

        // Force Angular to update the cards/table
        this.cdr.detectChanges();

        setTimeout(() => {
          this.createCharts();
        }, 100);

      },

      error: (err) => {
        console.error('Dashboard Error:', err);
      }

    });

  }

  createCharts(): void {

    this.assetChart?.destroy();
    this.requestChart?.destroy();

    const assetCanvas = document.getElementById('assetChart') as HTMLCanvasElement;
    const requestCanvas = document.getElementById('requestChart') as HTMLCanvasElement;

    if (!assetCanvas || !requestCanvas) {
      return;
    }

    this.assetChart = new Chart(assetCanvas, {

      type: 'doughnut',

      data: {
        labels: ['Available', 'Allocated'],
        datasets: [{
          data: [
            this.dashboard.availableAssets,
            this.dashboard.assignedAssets
          ],
          backgroundColor: [
            '#10B981',
            '#6366F1'
          ],
          borderWidth: 0
        }]
      },

      options: {
        responsive: true,
        maintainAspectRatio: false,
        cutout: '70%'
      }

    });

    this.requestChart = new Chart(requestCanvas, {

      type: 'bar',

      data: {
        labels: ['Pending', 'Completed'],
        datasets: [{
          data: [
            this.dashboard.pendingRequests,
            this.dashboard.totalRequests - this.dashboard.pendingRequests
          ],
          backgroundColor: [
            '#F59E0B',
            '#6366F1'
          ],
          borderRadius: 8
        }]
      },

      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: {
          legend: {
            display: false
          }
        },
        scales: {
          y: {
            beginAtZero: true
          }
        }
      }

    });

  }

}