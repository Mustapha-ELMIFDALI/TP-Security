import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { Order } from '../../model/order.model';

@Component({
  selector: 'app-orders',
  templateUrl: './orders.component.html',
  styleUrl: './orders.component.css',
})
export class OrdersComponent implements OnInit {
  public orders?: Order[];
  public errorMessage?: string;

  constructor(private http: HttpClient, private router: Router) {}

  ngOnInit(): void {
    this.http.get<Order[]>('http://localhost:8088/api/orders').subscribe({
      next: (data) => (this.orders = data),
      error: (err: HttpErrorResponse) => (this.errorMessage = err.message),
    });
  }

  getOrderDetails(order: Order) {
    this.router.navigate(['/order-details', order.id]);
  }
}
