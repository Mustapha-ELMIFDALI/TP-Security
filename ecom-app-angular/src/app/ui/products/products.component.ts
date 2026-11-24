import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit } from '@angular/core';
import { Product } from '../../model/product.model';

@Component({
  selector: 'app-products',
  templateUrl: './products.component.html',
  styleUrl: './products.component.css',
})
export class ProductsComponent implements OnInit {
  public products?: Product[];
  public errorMessage?: string;

  constructor(private http: HttpClient) {}

  ngOnInit(): void {
    this.http.get<Product[]>('http://localhost:8087/api/products').subscribe({
      next: (data) => (this.products = data),
      error: (err: HttpErrorResponse) => (this.errorMessage = err.message),
    });
  }
}
