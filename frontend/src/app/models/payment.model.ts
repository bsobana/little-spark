import { CustomerDetails } from './product.model';

export type PaymentMethod = 'RAZORPAY' | 'COD';

export interface CheckoutItemRequest {
  productId: number;
  quantity: number;
}

export interface CheckoutRequest extends CustomerDetails {
  paymentMethod: PaymentMethod;
  items: CheckoutItemRequest[];
}

export interface CheckoutResponse {
  orderNumber: string;
  razorpayOrderId?: string;
  keyId?: string;
  amountPaise: number;
  currency: string;
  paymentMethod: PaymentMethod;
  status: 'CREATED' | 'PAYMENT_PENDING' | 'PAID' | 'PAYMENT_FAILED' | 'CONFIRMED' | 'CANCELLED';
}

export interface PaymentVerificationRequest {
  orderNumber: string;
  razorpayOrderId: string;
  razorpayPaymentId: string;
  razorpaySignature: string;
}
