import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { ProductService } from '../../services/product.service';
import { Product } from '../../models/product.model';

@Component({
  selector: 'app-product-list',
  standalone: false,
  templateUrl: './product-list.component.html',
  styleUrls: ['./product-list.component.scss']
})
export class ProductListComponent implements OnInit {
  products: Product[] = [];
  filteredProducts: Product[] = [];
  searchTerm = '';
  selectedCollection = 'All';
  sortOption = 'featured';
  loading = true;
  error = '';

  constructor(
    private productService: ProductService,
    private route: ActivatedRoute
  ) {}

  ngOnInit(): void {
    this.route.queryParamMap.subscribe((params) => {
      this.selectedCollection = params.get('collection') || 'All';
      this.searchTerm = params.get('search') || '';
      this.applyFilters();
    });
    this.productService.getProducts().subscribe({
      next: (data) => {
        this.products = data;
        this.loading = false;
        this.applyFilters();
      },
      error: (err: Error) => {
        this.error = err.message;
        this.loading = false;
      }
    });
  }

  get collections(): string[] {
    return ['All', ...Array.from(new Set(this.products.map((product) => product.collection)))];
  }

  applyFilters(): void {
    const term = this.searchTerm.toLowerCase().trim();
    let items = this.products.filter((product) =>
      (this.selectedCollection === 'All' || product.collection === this.selectedCollection) &&
      (!term || `${product.name} ${product.collection} ${product.material} ${product.color}`.toLowerCase().includes(term))
    );
    if (this.sortOption === 'low') items = [...items].sort((a, b) => a.discountPrice - b.discountPrice);
    if (this.sortOption === 'high') items = [...items].sort((a, b) => b.discountPrice - a.discountPrice);
    if (this.sortOption === 'rating') items = [...items].sort((a, b) => b.rating - a.rating);
    if (this.sortOption === 'featured') items = [...items].sort((a, b) => Number(b.featured) - Number(a.featured));
    this.filteredProducts = items;
  }
}