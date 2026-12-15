import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { CartService } from './services/cart.service';
import { WishlistService } from './services/wishlist.service';
import { NotificationService } from './services/notification.service';

@Component({
  selector: 'app-root',
  standalone: false,
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.scss']
})
export class AppComponent implements OnInit {
  title = 'Little Spark';
  cartCount = 0;
  wishlistCount = 0;
  searchTerm = '';
  notification = '';
  menuOpen = false;
  newsletterSubmitted = false;

  constructor(
    private cartService: CartService,
    private wishlistService: WishlistService,
    private notifications: NotificationService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.cartService.items$.subscribe(() => this.cartCount = this.cartService.getCount());
    this.wishlistService.products$.subscribe(() => this.wishlistCount = this.wishlistService.products.length);
    this.notifications.message$.subscribe((message) => this.notification = message);
  }

  search(): void {
    this.router.navigate(['/shop'], { queryParams: { search: this.searchTerm.trim() } });
    this.menuOpen = false;
  }

  shop(collection?: string): void {
    this.router.navigate(['/shop'], { queryParams: collection ? { collection } : {} });
    this.menuOpen = false;
  }
}