import { Product } from './product.model';

export interface ProductItem {
  id: number;
  productId: string;
  price: number;
  quantity: number;
  product: Product;
}

export interface Order {
  id: string;
  date: string;
  state: 'PENDING' | 'CONFIRMED' | 'CANCELED';
  productItems: ProductItem[];
}
