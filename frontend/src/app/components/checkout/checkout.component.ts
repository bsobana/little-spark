import { Component, OnInit } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { CartService } from '../../services/cart.service';
import { PaymentMethod } from '../../models/payment.model';
import { PaymentService } from '../../services/payment.service';
import { AddressService } from '../../services/address.service';

@Component({
  selector: 'app-checkout',
  standalone: false,
  templateUrl: './checkout.component.html',
  styleUrls: ['./checkout.component.scss']
})
export class CheckoutComponent implements OnInit {
  submitted = false;
  orderId = '';
  paymentMethod: PaymentMethod = 'RAZORPAY';
  processing = false;
  error = '';
  form = this.fb.group({
    fullName: ['', Validators.required],
    email: ['', [Validators.required, Validators.email]],
    phone: ['', [Validators.required, Validators.pattern('[0-9]{10}')]],
    address: ['', Validators.required],
    city: ['', Validators.required],
    state: ['', Validators.required],
    pincode: ['', [Validators.required, Validators.pattern('[0-9]{6}')]]
  });

  constructor(
    public cart: CartService,
    private fb: FormBuilder,
    private router: Router,
    private paymentService: PaymentService,
    private addressService: AddressService
  ) {}

  ngOnInit(): void {
    this.addressService.getAddresses().subscribe({
      next: (addresses) => {
        const defaultAddress = addresses.find((address) => address.default) || addresses[0];
        if (!defaultAddress) return;
        this.form.patchValue({
          fullName: defaultAddress.fullName,
          phone: defaultAddress.phone,
          address: defaultAddress.addressLineOne,
          city: defaultAddress.city,
          state: defaultAddress.state,
          pincode: defaultAddress.pincode
        });
      }
    });
  }

  placeOrder(): void {
    this.submitted = true;
    this.error = '';
    if (this.form.invalid || !this.cart.items.length || this.processing) return;
    this.processing = true;
    const value = this.form.getRawValue();
    this.paymentService.createOrder({
      fullName: value.fullName!,
      email: value.email!,
      phone: value.phone!,
      address: value.address!,
      city: value.city!,
      state: value.state!,
      pincode: value.pincode!,
      paymentMethod: this.paymentMethod,
      items: this.cart.items.map((item) => ({
        productId: item.product.id,
        quantity: item.quantity
      }))
    }).subscribe({
      next: (response) => {
        if (this.paymentMethod === 'COD') {
          this.completeOrder(response.orderNumber, response.status);
        } else {
          this.openRazorpay(response);
        }
      },
      error: (error) => {
        this.processing = false;
        this.error = error.error?.message || 'Unable to create your order. Please try again.';
      }
    });
  }

  private openRazorpay(response: {
    orderNumber: string;
    razorpayOrderId?: string;
    keyId?: string;
    amountPaise: number;
    currency: string;
  }): void {
    if (!response.razorpayOrderId || !response.keyId || typeof window.Razorpay !== 'function') {
      this.processing = false;
      this.error = 'Secure payment could not be initialized. Please try again.';
      return;
    }
    const customer = this.form.getRawValue();
    const razorpay = new window.Razorpay({
      key: response.keyId,
      amount: response.amountPaise,
      currency: response.currency,
      name: 'Little Spark',
      description: 'Jewellery order',
      order_id: response.razorpayOrderId,
      prefill: {
        name: customer.fullName || '',
        email: customer.email || '',
        contact: customer.phone || ''
      },
      theme: { color: '#742d49' },
      config: {
        display: {
          blocks: {
            upi: {
              name: 'UPI',
              instruments: [{ method: 'upi' }]
            },
            cards: {
              name: 'Credit & Debit Cards',
              instruments: [{ method: 'card' }]
            },
            banking: {
              name: 'Net Banking',
              instruments: [{ method: 'netbanking' }]
            },
            wallets: {
              name: 'Wallets',
              instruments: [{ method: 'wallet' }]
            }
          },
          sequence: ['block.upi', 'block.cards', 'block.banking', 'block.wallets'],
          preferences: { show_default_blocks: false }
        }
      },
      handler: (payment) => {
        this.paymentService.verifyPayment({
          orderNumber: response.orderNumber,
          razorpayOrderId: payment.razorpay_order_id,
          razorpayPaymentId: payment.razorpay_payment_id,
          razorpaySignature: payment.razorpay_signature
        }).subscribe({
          next: (verified) => this.completeOrder(verified.orderNumber, verified.status),
          error: (error) => {
            this.processing = false;
            this.error = error.error?.message || 'Payment verification failed. Please contact support.';
          }
        });
      },
      modal: {
        ondismiss: () => {
          this.processing = false;
          this.error = 'Payment was cancelled. Your bag is still available.';
        }
      }
    });
    razorpay.on('payment.failed', (event) => {
      this.processing = false;
      this.error = event.error?.description || 'Payment failed. Please try another payment method.';
    });
    razorpay.open();
  }

  private completeOrder(orderNumber: string, status: string): void {
    if (status !== 'CONFIRMED' && status !== 'PAID') {
      this.processing = false;
      this.error = 'The order is not confirmed yet. Please check your order status.';
      return;
    }
    this.orderId = orderNumber;
    localStorage.setItem('little-spark-last-order', JSON.stringify({
      orderId: orderNumber,
      customer: this.form.value,
      items: this.cart.items,
      total: this.cart.getTotal(),
      paymentMethod: this.paymentMethod,
      status
    }));
    this.cart.clear();
    this.processing = false;
  }

  continueShopping(): void {
    this.router.navigate(['/shop']);
  }
}
