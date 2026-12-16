import { Injectable } from '@angular/core';
import { BehaviorSubject } from 'rxjs';
import { CartItem, Product } from '../models/product.model';

@Injectable({ providedIn: 'root' })
export class CartService {
  private readonly storageKey = 'little-spark-cart';
  private readonly itemsSubject = new BehaviorSubject<CartItem[]>(this.load());

  readonly items$ = this.itemsSubject.asObservable();

  get items(): CartItem[] {
    return this.itemsSubject.value;
  }

  add(product: Product, quantity = 1): void {
    const items = [...this.items];
    const existing = items.find((item) => item.product.id === product.id);
    if (existing) {
      existing.quantity = Math.min(existing.quantity + quantity, product.quantity);
    } else {
      items.push({ product, quantity });
    }
    this.update(items);
  }

  updateQuantity(productId: number, quantity: number): void {
    const items = this.items.map((item) =>
      item.product.id === productId
        ? { ...item, quantity: Math.max(1, Math.min(quantity, item.product.quantity)) }
        : item
    );
    this.update(items);
  }

  remove(productId: number): void {
    this.update(this.items.filter((item) => item.product.id !== productId));
  }

  clear(): void {
    this.update([]);
  }

  getCount(): number {
    return this.items.reduce((total, item) => total + item.quantity, 0);
  }

  getSubtotal(): number {
    return this.items.reduce((total, item) => total + item.product.discountPrice * item.quantity, 0);
  }

  getSavings(): number {
    return this.items.reduce(
      (total, item) => total + (item.product.price - item.product.discountPrice) * item.quantity,
      0
    );
  }

  getDelivery(): number {
    return this.getSubtotal() >= 499 || this.items.length === 0 ? 0 : 99;
  }

  getTotal(): number {
    return this.getSubtotal() + this.getDelivery();
  }

  private update(items: CartItem[]): void {
    this.itemsSubject.next(items);
    localStorage.setItem(this.storageKey, JSON.stringify(items));
  }

  private load(): CartItem[] {
    try {
      return JSON.parse(localStorage.getItem(this.storageKey) || '[]') as CartItem[];
    } catch {
      return [];
    }
  }
}
