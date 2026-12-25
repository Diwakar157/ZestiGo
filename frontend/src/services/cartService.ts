import axios from "axios";
import { apiClient } from "./apiClient";
import type { CartItem } from "@/utils/types";

export interface AddCartItemInput {
  foodItemId: string;
  restaurantId?: string;
  restaurantName?: string;
  name: string;
  price: number;
  quantity?: number;
}

export const cartService = {
  async getCart(): Promise<CartItem[]> {
    try {
      const response = await apiClient.get<CartItem[]>("/api/cart");
      return response.data;
    } catch {
      return [];
    }
  },

  async addItem(input: AddCartItemInput): Promise<CartItem[]> {
    try {
      const response = await apiClient.post<CartItem[]>("/api/cart/items", {
        foodItemId: input.foodItemId,
        restaurantId: input.restaurantId,
        restaurantName: input.restaurantName,
        name: input.name,
        price: input.price,
        quantity: input.quantity ?? 1,
      });
      return response.data;
    } catch (error: unknown) {
      console.error("Cart Error:", error);
      if (axios.isAxiosError(error)) {
        console.error("Status:", error.response?.status);
        console.error("Response:", error.response?.data);
      }
      throw error;
    }
  },

  async removeItem(foodItemId: string): Promise<CartItem[]> {
    const response = await apiClient.delete<CartItem[]>(`/api/cart/items/${foodItemId}`);
    return response.data;
  },

  async updateQuantity(foodItemId: string, quantity: number): Promise<CartItem[]> {
    const response = await apiClient.put<CartItem[]>(`/api/cart/items/${foodItemId}`, null, {
      params: { quantity },
    });
    return response.data;
  },

  async clearCart(): Promise<void> {
    await apiClient.delete("/api/cart");
  },
};
