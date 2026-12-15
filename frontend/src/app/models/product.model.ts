export interface Product {
  id: number;
  name: string;
  description: string;
  category: string;
  price: number;
  discountPrice: number;
  imageUrl: string;
  secondaryImageUrl?: string;
  thirdImageUrl?: string;
  quantity: number;
  material: string;
  color: string;
  rating: number;
  reviews: number;
  featured: boolean;
  collection: string;
  badge?: string;
}

export interface CartItem {
  product: Product;
  quantity: number;
}

export interface CustomerDetails {
  fullName: string;
  email: string;
  phone: string;
  address: string;
  city: string;
  state: string;
  pincode: string;
}
