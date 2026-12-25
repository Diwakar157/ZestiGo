import { createFileRoute, Link, useNavigate } from "@tanstack/react-router";
import { useState } from "react";
import { useQuery } from "@tanstack/react-query";
import { useAuth } from "@clerk/tanstack-react-start";
import { toast } from "sonner";
import {
  ArrowRight,
  CheckCircle2,
  Clock,
  Plus,
  ShieldCheck,
  ShoppingBag,
  Store,
  Truck,
} from "lucide-react";
import { OfferBanner } from "@/components/OfferBanner";
import { Button } from "@/components/Button";
import { InputField } from "@/components/InputField";
import { useCart } from "@/context/CartContext";
import { contentService } from "@/services/contentService";

export const Route = createFileRoute("/")({
  head: () => ({
    meta: [
      { title: "Zestigo — Food Order & Delivery Management" },
      {
        name: "description",
        content:
          "Place orders, pay securely with Razorpay or COD, and track fulfillment and delivery in real time.",
      },
      { property: "og:title", content: "Zestigo — Food Order & Delivery Management" },
      {
        property: "og:description",
        content: "Place orders, pay securely, and track delivery in real time.",
      },
    ],
  }),
  component: Landing,
});

function Landing() {
  const { isSignedIn } = useAuth();
  const { addItem, count } = useCart();
  const navigate = useNavigate();

  const [restaurantId, setRestaurantId] = useState("rest-101");
  const [restaurantName, setRestaurantName] = useState("Partner Kitchen #101");
  const [itemName, setItemName] = useState("Signature Biryani Bowl");
  const [price, setPrice] = useState("299");
  const [quantity, setQuantity] = useState("1");
  const [adding, setAdding] = useState(false);

  const { data: testimonials } = useQuery({
    queryKey: ["testimonials"],
    queryFn: () => contentService.getTestimonials(),
  });

  async function handleAddOrderItem(e: React.FormEvent) {
    e.preventDefault();
    if (!isSignedIn) {
      toast.info("Please sign in to add items to your cart.");
      navigate({ to: "/login", search: { redirect: "/" } });
      return;
    }

    const parsedPrice = Number(price);
    const parsedQty = Math.max(1, Math.floor(Number(quantity) || 1));
    if (!itemName.trim() || !Number.isFinite(parsedPrice) || parsedPrice <= 0) {
      toast.error("Please enter a valid item name and positive price.");
      return;
    }

    setAdding(true);
    try {
      const slug = itemName
        .trim()
        .toLowerCase()
        .replace(/[^a-z0-9]+/g, "-")
        .replace(/^-|-$/g, "");
      await addItem({
        foodItemId: `${restaurantId.trim() || "rest-default"}-${slug || "item"}`,
        restaurantId: restaurantId.trim() || "rest-default",
        restaurantName: restaurantName.trim() || "Partner Kitchen",
        name: itemName.trim(),
        price: parsedPrice,
        quantity: parsedQty,
      });
    } finally {
      setAdding(false);
    }
  }

  return (
    <div className="bg-background">
      {/* Hero */}
      <section className="relative overflow-hidden bg-gradient-hero py-20 text-primary-foreground sm:py-24">
        <div className="mx-auto max-w-7xl px-4 sm:px-6">
          <div className="max-w-2xl">
            <span className="inline-flex items-center gap-2 rounded-full bg-white/15 px-4 py-1.5 text-xs font-semibold uppercase tracking-wider backdrop-blur-sm">
              Food Order &amp; Delivery Platform
            </span>
            <h1 className="mt-5 text-4xl font-extrabold tracking-tight sm:text-5xl">
              Seamless Ordering, Fulfillment &amp; Live Delivery
            </h1>
            <p className="mt-4 text-base opacity-90 sm:text-lg">
              Create customer orders with decoupled restaurant identifiers, process payments via
              Razorpay or COD, and track fulfillment through delivery in real time.
            </p>
            <div className="mt-8 flex flex-wrap gap-3">
              <a href="#order-builder">
                <Button variant="secondary" size="lg">
                  Create Order <ArrowRight className="size-4" />
                </Button>
              </a>
              <Link to="/orders">
                <Button
                  variant="outline"
                  size="lg"
                  className="border-white/30 bg-white/10 text-white hover:bg-white/20"
                >
                  Track My Orders
                </Button>
              </Link>
            </div>
            <div className="mt-8 flex flex-wrap gap-6 text-sm opacity-90">
              <span className="flex items-center gap-1.5">
                <ShoppingBag className="size-4" /> Customer Orders
              </span>
              <span className="flex items-center gap-1.5">
                <Store className="size-4" /> Fulfillment Tracking
              </span>
              <span className="flex items-center gap-1.5">
                <Truck className="size-4" /> Delivery Assignment
              </span>
              <span className="flex items-center gap-1.5">
                <ShieldCheck className="size-4" /> Razorpay &amp; COD
              </span>
            </div>
          </div>
        </div>
      </section>

      {/* Architecture Overview */}
      <section className="mx-auto max-w-7xl px-4 py-12 sm:px-6">
        <div className="grid gap-5 md:grid-cols-3">
          <ServiceCard
            icon={<ShoppingBag className="size-6" />}
            title="1. Order Service"
            description="Create, pay for, cancel, and track customer orders with decoupled restaurant IDs."
          />
          <ServiceCard
            icon={<Clock className="size-6" />}
            title="2. Restaurant Fulfillment"
            description="Manage order acceptance, rejection, kitchen preparation, and pickup readiness."
          />
          <ServiceCard
            icon={<CheckCircle2 className="size-6" />}
            title="3. Delivery Service"
            description="Track delivery partner availability, assignment, pickup, and final delivery."
          />
        </div>
      </section>

      {/* Quick Order Builder */}
      <section id="order-builder" className="mx-auto max-w-7xl px-4 py-8 sm:px-6">
        <div className="rounded-4xl border border-border bg-card p-6 shadow-card sm:p-8">
          <div className="flex flex-wrap items-center justify-between gap-4">
            <div>
              <p className="text-sm font-semibold uppercase tracking-wide text-primary">
                Order Service
              </p>
              <h2 className="mt-1 text-2xl font-bold text-foreground">Create a New Order</h2>
              <p className="mt-1 text-sm text-muted-foreground">
                Add items using a plain restaurant ID, then proceed to cart &amp; checkout.
              </p>
            </div>
            {count > 0 && (
              <Link to="/cart">
                <Button>
                  View Cart ({count}) <ArrowRight className="size-4" />
                </Button>
              </Link>
            )}
          </div>

          <form
            onSubmit={handleAddOrderItem}
            className="mt-6 grid gap-4 sm:grid-cols-2 lg:grid-cols-5"
          >
            <InputField
              label="Restaurant ID"
              value={restaurantId}
              onChange={(e) => setRestaurantId(e.target.value)}
              placeholder="e.g. rest-101"
              required
            />
            <InputField
              label="Restaurant Name"
              value={restaurantName}
              onChange={(e) => setRestaurantName(e.target.value)}
              placeholder="e.g. Partner Kitchen #101"
              required
            />
            <InputField
              label="Item Name"
              value={itemName}
              onChange={(e) => setItemName(e.target.value)}
              placeholder="e.g. Paneer Tikka Bowl"
              required
            />
            <InputField
              label="Unit Price (₹)"
              type="number"
              min="1"
              step="1"
              value={price}
              onChange={(e) => setPrice(e.target.value)}
              required
            />
            <div className="flex items-end gap-2">
              <div className="w-24">
                <InputField
                  label="Qty"
                  type="number"
                  min="1"
                  value={quantity}
                  onChange={(e) => setQuantity(e.target.value)}
                  required
                />
              </div>
              <Button type="submit" disabled={adding} className="flex-1">
                <Plus className="size-4" /> {adding ? "Adding..." : "Add"}
              </Button>
            </div>
          </form>
        </div>
      </section>

      {/* Offers */}
      <section className="mx-auto max-w-7xl px-4 py-8 sm:px-6">
        <SectionHeading title="Exclusive offers" subtitle="Save more on every order" />
        <div className="mt-8 grid gap-5 md:grid-cols-3">
          <OfferBanner title="Flat ₹100 Off" subtitle="On orders above ₹299" code="FLAT100" />
          <OfferBanner title="Free Delivery" subtitle="On orders above ₹199" code="FREEDEL" />
          <OfferBanner title="50% OFF" subtitle="Up to ₹120 off" code="HALF50" />
        </div>
      </section>

      {/* Testimonials */}
      <section className="mx-auto max-w-7xl px-4 py-14 sm:px-6">
        <SectionHeading title="Customer feedback" subtitle="Order & delivery experience" />
        <div className="mt-8 grid gap-5 md:grid-cols-3">
          {testimonials?.map((t) => (
            <figure key={t.name} className="rounded-3xl bg-card p-6 shadow-soft">
              <div className="mb-3 text-2xl text-primary">★★★★★</div>
              <blockquote className="text-sm text-foreground">"{t.text}"</blockquote>
              <figcaption className="mt-4">
                <p className="font-semibold text-foreground">{t.name}</p>
                <p className="text-xs text-muted-foreground">{t.role}</p>
              </figcaption>
            </figure>
          ))}
        </div>
      </section>
    </div>
  );
}

function ServiceCard({
  icon,
  title,
  description,
}: {
  icon: React.ReactNode;
  title: string;
  description: string;
}) {
  return (
    <div className="rounded-3xl border border-border bg-card p-6 shadow-soft">
      <div className="flex size-12 items-center justify-center rounded-2xl bg-secondary text-primary">
        {icon}
      </div>
      <h3 className="mt-4 text-lg font-bold text-foreground">{title}</h3>
      <p className="mt-1.5 text-sm text-muted-foreground">{description}</p>
    </div>
  );
}

function SectionHeading({
  title,
  subtitle,
  action,
}: {
  title: string;
  subtitle?: string;
  action?: React.ReactNode;
}) {
  return (
    <div className="flex items-end justify-between gap-4">
      <div>
        {subtitle && (
          <p className="text-sm font-semibold uppercase tracking-wide text-primary">{subtitle}</p>
        )}
        <h2 className="mt-1 text-2xl font-bold text-foreground sm:text-3xl">{title}</h2>
      </div>
      {action}
    </div>
  );
}
