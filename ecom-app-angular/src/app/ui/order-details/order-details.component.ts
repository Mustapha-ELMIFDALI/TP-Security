import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { Order } from '../../model/order.model';

@Component({
  selector: 'app-order-details',
  templateUrl: './order-details.component.html',
  styleUrl: './order-details.component.css',
})
export class OrderDetailsComponent implements OnInit {
  public orderId: string;
  public orderDetails?: Order;
  public errorMessage?: string;

  constructor(private http: HttpClient, route: ActivatedRoute) {
    this.orderId = route.snapshot.params['id'];
  }

  ngOnInit(): void {
    this.http.get<Order>('http://localhost:8088/api/orders/' + this.orderId).subscribe({
      next: (data) => (this.orderDetails = data),
      error: (err: HttpErrorResponse) => (this.errorMessage = err.message),
    });
  }

  getTotal(order: Order): number {
    return order.productItems.reduce((total, item) => total + item.price * item.quantity, 0);
  }
}
