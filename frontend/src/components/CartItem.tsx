import { Minus, Plus, Trash2, UtensilsCrossed } from "lucide-react";
import { useCart } from "@/context/CartContext";
import { formatCurrency } from "@/utils/format";
import type { CartItem as CartItemType } from "@/utils/types";

export function CartItem({ item }: { item: CartItemType }) {
  const { updateQuantity, removeItem } = useCart();
  const { foodItemId, name, price, restaurantName, quantity } = item;

  return (
    <div className="flex items-center gap-4 rounded-3xl bg-card p-4 shadow-soft">
      <div className="flex size-16 shrink-0 items-center justify-center rounded-2xl bg-secondary text-primary">
        <UtensilsCrossed className="size-6" />
      </div>
      <div className="min-w-0 flex-1">
        <h4 className="truncate font-semibold text-foreground">{name}</h4>
        {restaurantName && (
          <p className="truncate text-xs text-muted-foreground">{restaurantName}</p>
        )}
        <p className="text-sm text-muted-foreground">{formatCurrency(price)}</p>
        <div className="mt-2 inline-flex items-center gap-3 rounded-full bg-secondary px-2 py-1">
          <button
            onClick={() => {
              if (quantity === 1) {
                removeItem(foodItemId);
              } else {
                updateQuantity(foodItemId, quantity - 1);
              }
            }}
            aria-label="Decrease quantity"
            className="flex size-7 items-center justify-center rounded-full bg-card text-foreground shadow-soft transition-transform active:scale-90"
          >
            <Minus className="size-3.5" />
          </button>
          <span className="w-5 text-center text-sm font-semibold">{quantity}</span>
          <button
            onClick={() => updateQuantity(foodItemId, quantity + 1)}
            aria-label="Increase quantity"
            className="flex size-7 items-center justify-center rounded-full bg-primary text-primary-foreground shadow-soft transition-transform active:scale-90"
          >
            <Plus className="size-3.5" />
          </button>
        </div>
      </div>
      <div className="flex flex-col items-end gap-2">
        <span className="font-bold text-foreground">{formatCurrency(price * quantity)}</span>
        <button
          onClick={() => removeItem(foodItemId)}
          aria-label={`Remove ${name}`}
          className="text-muted-foreground transition-colors hover:text-destructive"
        >
          <Trash2 className="size-4" />
        </button>
      </div>
    </div>
  );
}
