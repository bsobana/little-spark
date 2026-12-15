import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { Product } from '../../models/product.model';
import { ProductService } from '../../services/product.service';

@Component({
  selector: 'app-home',
  standalone: false,
  templateUrl: './home.component.html',
  styleUrls: ['./home.component.scss']
})
export class HomeComponent implements OnInit {
  products: Product[] = [];
  loading = true;
  collections = [
    ['Pearl Earrings', 'pearl-hearts.jpeg'],
    ['Jhumkas', 'jhumka-kundan.jpeg'],
    ['Chandbalis', 'chandbali-pearl.jpeg'],
    ['Stud Earrings', 'stud-fashion.jpg'],
    ['Hoop Earrings', 'hoop-gold.jpeg'],
    ['Western Earrings', 'western-modern.jpeg'],
    ['Floral Earrings', 'floral-bloom.jpeg'],
    ['Bridal Earrings', 'bridal-heritage.jpeg']
  ];

  constructor(private productService: ProductService, private router: Router) {}

  ngOnInit(): void {
    this.productService.getProducts().subscribe({
      next: (products) => {
        this.products = products;
        this.loading = false;
      },
      error: () => (this.loading = false)
    });
  }

  shop(collection?: string): void {
    this.router.navigate(['/shop'], { queryParams: collection ? { collection } : {} });
  }

  get bestSellers(): Product[] {
    return this.products.filter((product) => product.featured).slice(0, 4);
  }

  get newArrivals(): Product[] {
    return [...this.products].sort((a, b) => b.id - a.id).slice(0, 4);
  }
}
