"use server";

import { prisma } from "@/lib/prisma";
import { requireAdmin } from "@/lib/auth";

export interface NotificationItem {
  id: string;
  type: "order" | "user";
  title: string;
  description: string;
  createdAt: string; // ISO string for client serialization
  link: string;
}

export async function getNotifications(): Promise<NotificationItem[]> {
  try {
    await requireAdmin();
  } catch {
    return [];
  }

  const recentOrders = await prisma.order.findMany({
    where: {
      status: {
        in: ["PENDING_PAYMENT", "CONFIRMED"],
      },
    },
    orderBy: {
      createdAt: "desc",
    },
    take: 5,
    include: {
      user: {
        select: {
          name: true,
        },
      },
    },
  });

  return recentOrders.map((order) => ({
    id: `order-${order.id}`,
    type: "order",
    title: "New Order Received",
    description: `Order #${order.id.slice(0, 8)} placed by ${order.user.name} for ₹${Number(order.totalAmount)}`,
    createdAt: order.createdAt ? order.createdAt.toISOString() : new Date().toISOString(),
    link: `/admin/orders/${order.id}`,
  }));
}
