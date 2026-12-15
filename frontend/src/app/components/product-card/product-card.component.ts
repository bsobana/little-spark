import { Component, Input } from '@angular/core';
import { Router } from '@angular/router';
import { Product } from '../../models/product.model';
import { CartService } from '../../services/cart.service';
import { NotificationService } from '../../services/notification.service';
import { WishlistService } from '../../services/wishlist.service';

@Component({
  selector: 'app-product-card',
  standalone: false,
  templateUrl: './product-card.component.html',
  styleUrls: ['./product-card.component.scss']
})
export class ProductCardComponent {
  @Input({ required: true }) product!: Product;

  constructor(
    private router: Router,
    private cartService: CartService,
    private wishlistService: WishlistService,
    private notifications: NotificationService
  ) {}

  get discount(): number {
    return Math.round((1 - this.product.discountPrice / this.product.price) * 100);
  }

  get isWishlisted(): boolean {
    return this.wishlistService.isWishlisted(this.product.id);
  }

  view(): void {
    this.router.navigate(['/products', this.product.id]);
  }

  toggleWishlist(): void {
    this.wishlistService.toggle(this.product);
    this.notifications.show(
      this.isWishlisted ? 'Added to your wishlist' : 'Removed from your wishlist'
    );
  }

  addToCart(): void {
    this.cartService.add(this.product);
    this.notifications.show(`${this.product.name} added to cart`);
  }
}
