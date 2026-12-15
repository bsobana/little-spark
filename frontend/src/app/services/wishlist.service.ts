import { Injectable } from '@angular/core';
import { BehaviorSubject } from 'rxjs';
import { Product } from '../models/product.model';

@Injectable({ providedIn: 'root' })
export class WishlistService {
  private readonly storageKey = 'little-spark-wishlist';
  private readonly productsSubject = new BehaviorSubject<Product[]>(this.load());

  readonly products$ = this.productsSubject.asObservable();

  get products(): Product[] {
    return this.productsSubject.value;
  }

  toggle(product: Product): void {
    const exists = this.products.some((item) => item.id === product.id);
    const products = exists
      ? this.products.filter((item) => item.id !== product.id)
      : [...this.products, product];
    this.productsSubject.next(products);
    localStorage.setItem(this.storageKey, JSON.stringify(products));
  }

  isWishlisted(productId: number): boolean {
    return this.products.some((item) => item.id === productId);
  }

  private load(): Product[] {
    try {
      return JSON.parse(localStorage.getItem(this.storageKey) || '[]') as Product[];
    } catch {
      return [];
    }
  }
}
