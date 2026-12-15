import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { ProductService } from '../../services/product.service';
import { Product } from '../../models/product.model';
import { CartService } from '../../services/cart.service';

@Component({
  selector: 'app-product-detail',
  standalone: false,
  templateUrl: './product-detail.component.html',
  styleUrls: ['./product-detail.component.scss']
})
export class ProductDetailComponent implements OnInit {
  product: Product | undefined;
  related: Product[] = [];
  quantity = 1;
  selectedImage = '';
  loading = true;
  error = '';

  constructor(
    private route: ActivatedRoute,
    private productService: ProductService,
    private cartService: CartService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.route.paramMap.subscribe((params) => {
      const id = params.get('id');
      if (!id) return;
      this.loading = true;
      this.productService.getProductById(id).subscribe({
        next: (product) => {
          this.product = product;
          this.selectedImage = product.imageUrl;
          this.quantity = 1;
          this.productService.getProducts().subscribe((products) => {
            this.related = products.filter((item) => item.id !== product.id).slice(0, 4);
          });
          this.loading = false;
        },
        error: (err: Error) => {
          this.error = err.message;
          this.loading = false;
        }
      });
    });
  }

  addToCart(product: Product): void {
    this.cartService.add(product, this.quantity);
  }

  buyNow(product: Product): void {
    this.cartService.add(product, this.quantity);
    this.router.navigate(['/checkout']);
  }

  get images(): string[] {
    if (!this.product) return [];
    return [this.product.imageUrl, this.product.secondaryImageUrl, this.product.thirdImageUrl].filter(Boolean) as string[];
  }

  get discount(): number {
    return this.product ? Math.round((1 - this.product.discountPrice / this.product.price) * 100) : 0;
  }
}