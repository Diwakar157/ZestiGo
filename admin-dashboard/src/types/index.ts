import type { Order, OrderItem, Payment, User, DeliveryPartner } from "@prisma/client";

// ─── Dashboard Types ─────────────────────────────────────

export interface DashboardStats {
  totalUsers: number;
  totalOrders: number;
  totalRevenue: number;
  pendingOrders: number;
  deliveredOrders: number;
  activeDeliveryPartners: number;
}

export interface RevenueDataPoint {
  date: string;
  revenue: number;
}

export interface OrderStatusCount {
  status: string;
  count: number;
}

// ─── Order Types ─────────────────────────────────────────

export type OrderWithRelations = Order & {
  user: Pick<User, "id" | "name" | "email" | "avatar">;
  items: OrderItem[];
  payment: Payment | null;
};

// ─── User Types ──────────────────────────────────────────

export type UserWithStats = User & {
  _count: {
    orders: number;
  };
};

// ─── Delivery Types ──────────────────────────────────────

export type DeliveryPartnerWithUser = DeliveryPartner & {
  user: Pick<User, "id" | "name" | "email" | "phone" | "avatar">;
};

// ─── Pagination ──────────────────────────────────────────

export interface PaginatedResult<T> {
  data: T[];
  total: number;
  page: number;
  pageSize: number;
  totalPages: number;
}

// ─── Analytics Types ─────────────────────────────────────

export interface AnalyticsDataPoint {
  label: string;
  value: number;
}

export interface MonthlyData {
  month: string;
  revenue: number;
  orders: number;
}
