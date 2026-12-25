// Centralized TypeScript domain models for Zestigo.

export interface User {
  id: string;
  name: string;
  email: string;
  phone: string;
  avatar: string;
}

export interface CartItem {
  foodItemId: string;
  restaurantId?: string;
  restaurantName?: string;
  name: string;
  price: number;
  quantity: number;
}

export interface Coupon {
  code: string;
  description: string;
  type: "percent" | "flat";
  value: number;
  minOrder: number;
}

export type OrderStatus =
  | "PENDING_PAYMENT"
  | "CONFIRMED"
  | "PREPARING"
  | "PICKED_UP"
  | "OUT_FOR_DELIVERY"
  | "DELIVERED"
  | "CANCELLED";

export interface Order {
  id: string;
  items: CartItem[];
  total: number;
  status: OrderStatus;
  createdAt: string;
  restaurantId: string;
  restaurantName: string;
  address: string;
  paymentMethod?: string;
  paymentStatus?: string;
}

export interface Address {
  id: string;
  label: string;
  line: string;
  isDefault: boolean;
  latitude?: number;
  longitude?: number;
  placeId?: string;
}

export interface PaymentMethod {
  id: string;
  label: string;
}

export interface Testimonial {
  name: string;
  text: string;
  role: string;
}

export interface Faq {
  q: string;
  a: string;
}
