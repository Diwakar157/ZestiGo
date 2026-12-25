package com.zestigo.config;

import com.zestigo.entity.*;
import com.zestigo.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Component
public class DatabaseSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final AddressRepository addressRepository;
    private final CouponRepository couponRepository;
    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final CartRepository cartRepository;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbcTemplate;

    public DatabaseSeeder(
            UserRepository userRepository,
            AddressRepository addressRepository,
            CouponRepository couponRepository,
            OrderRepository orderRepository,
            PaymentRepository paymentRepository,
            CartRepository cartRepository,
            PasswordEncoder passwordEncoder,
            JdbcTemplate jdbcTemplate) {
        this.userRepository = userRepository;
        this.addressRepository = addressRepository;
        this.couponRepository = couponRepository;
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
        this.cartRepository = cartRepository;
        this.passwordEncoder = passwordEncoder;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    @Transactional
    public void run(String... args) {
        // Idempotency check: only seed if users table is empty
        if (userRepository.count() > 0) {
            return;
        }

        createDeliveryPartnersTable();

        Map<String, User> usersMap = seedUsers();
        userRepository.flush();

        seedAddresses(usersMap);
        seedCarts(usersMap);
        seedCoupons();
        seedDeliveryPartners(usersMap);
        seedOrdersAndPayments(usersMap);

        System.out.println("Seeded demo users, addresses, coupons, delivery partners, and sample orders.");
    }

    private void createDeliveryPartnersTable() {
        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS delivery_partners (" +
                "id VARCHAR(36) PRIMARY KEY," +
                "user_id VARCHAR(36) UNIQUE NOT NULL," +
                "vehicle_type VARCHAR(20) NOT NULL DEFAULT 'BIKE'," +
                "is_available BOOLEAN NOT NULL DEFAULT TRUE," +
                "earnings DECIMAL(10,2) NOT NULL DEFAULT 0.00," +
                "current_lat DOUBLE PRECISION," +
                "current_lng DOUBLE PRECISION," +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE" +
                ")");
    }

    private Map<String, User> seedUsers() {
        Map<String, User> map = new HashMap<>();
        String encodedPassword = passwordEncoder.encode("password");

        String[][] customersData = {
            {"u1", "Diwakar", "diwakar@zestigo.com", "9876543211"},
            {"u2", "Rahul", "rahul@zestigo.com", "9876543212"},
            {"u3", "Shreya", "shreya@zestigo.com", "9876543213"},
            {"u4", "Aditi", "aditi@zestigo.com", "9876543214"},
            {"u5", "Kiran", "kiran@zestigo.com", "9876543215"}
        };

        for (String[] data : customersData) {
            User user = User.builder()
                    .id(data[0])
                    .name(data[1])
                    .email(data[2])
                    .password(encodedPassword)
                    .phone(data[3])
                    .role(Role.ROLE_USER)
                    .provider(AuthProvider.LOCAL)
                    .build();
            map.put(data[1], userRepository.save(user));
        }

        String[][] deliveryData = {
            {"d1", "Rahul Kumar", "rahulkumar@zestigo.com", "9900112231"},
            {"d2", "Akash Singh", "akashsingh@zestigo.com", "9900112232"},
            {"d3", "Praveen R", "praveenr@zestigo.com", "9900112233"},
            {"d4", "Manoj Kumar", "manojkumar@zestigo.com", "9900112234"},
            {"d5", "Santhosh M", "santhoshm@zestigo.com", "9900112235"}
        };

        for (String[] data : deliveryData) {
            User user = User.builder()
                    .id(data[0])
                    .name(data[1])
                    .email(data[2])
                    .password(encodedPassword)
                    .phone(data[3])
                    .role(Role.ROLE_DELIVERY)
                    .provider(AuthProvider.LOCAL)
                    .build();
            map.put(data[1], userRepository.save(user));
        }

        return map;
    }

    private void seedAddresses(Map<String, User> usersMap) {
        String[][] addressesData = {
            {"u1", "Home", "12, 4th Block, Koramangala, Bengaluru", "12.9352", "77.6245"},
            {"u2", "Home", "80 Feet Rd, Sector 3, HSR Layout, Bengaluru", "12.9105", "77.6450"},
            {"u3", "Home", "299, 100 Feet Rd, Indiranagar, Bengaluru", "12.9719", "77.6412"},
            {"u4", "Home", "15, 4th Block, Jayanagar, Bengaluru", "12.9307", "77.5838"},
            {"u5", "Home", "44, Sampige Rd, Malleshwaram, Bengaluru", "12.9962", "77.5714"}
        };

        for (String[] data : addressesData) {
            User user = usersMap.get(userRepository.findById(data[0]).orElseThrow().getName());
            Address address = Address.builder()
                    .id("addr_" + data[0])
                    .user(user)
                    .label(data[1])
                    .line(data[2])
                    .isDefault(true)
                    .latitude(Double.parseDouble(data[3]))
                    .longitude(Double.parseDouble(data[4]))
                    .placeId("place_" + data[0])
                    .build();
            addressRepository.save(address);
        }
    }

    private void seedCarts(Map<String, User> usersMap) {
        for (User user : usersMap.values()) {
            if (user.getRole() == Role.ROLE_USER) {
                Cart cart = new Cart();
                cart.setId("cart_" + user.getId());
                cart.setUser(user);
                cartRepository.save(cart);
            }
        }
    }

    private void seedCoupons() {
        String[][] couponsData = {
            {"FLAT100", "Flat ₹100 off your order above ₹299", "flat", "100.00", "299.00"},
            {"FREEDEL", "Free delivery on orders above ₹199", "flat", "40.00", "199.00"},
            {"HALF50", "50% off up to ₹120", "percent", "50.00", "199.00"},
            {"BOGO", "Buy 1 Get 1 Free on select items", "percent", "50.00", "249.00"},
            {"FESTIVE25", "Festival special: 25% off your order", "percent", "25.00", "249.00"},
            {"ZESTIGO75", "Extra ₹75 OFF above ₹349 using ZESTIGO75", "flat", "75.00", "349.00"},
            {"WELCOME125", "Flat ₹125 OFF on first order above ₹399", "flat", "125.00", "399.00"}
        };

        for (String[] data : couponsData) {
            Coupon coupon = Coupon.builder()
                    .code(data[0])
                    .description(data[1])
                    .type(data[2])
                    .value(new BigDecimal(data[3]))
                    .minOrder(new BigDecimal(data[4]))
                    .active(true)
                    .build();
            couponRepository.save(coupon);
        }
    }

    private void seedDeliveryPartners(Map<String, User> usersMap) {
        String[][] partnersData = {
            {"dp1", "Rahul Kumar", "BIKE", "true", "450.00"},
            {"dp2", "Akash Singh", "SCOOTER", "true", "520.00"},
            {"dp3", "Praveen R", "BICYCLE", "true", "280.00"},
            {"dp4", "Manoj Kumar", "BIKE", "true", "610.00"},
            {"dp5", "Santhosh M", "CAR", "true", "890.00"}
        };

        for (String[] data : partnersData) {
            User user = usersMap.get(data[1]);
            if (user != null) {
                jdbcTemplate.update("INSERT INTO delivery_partners (id, user_id, vehicle_type, is_available, earnings, current_lat, current_lng) " +
                                "VALUES (?, ?, ?, ?, ?, ?, ?) " +
                                "ON CONFLICT (user_id) DO NOTHING",
                        data[0], user.getId(), data[2], Boolean.parseBoolean(data[3]), new BigDecimal(data[4]), 12.9716, 77.5946);
            }
        }
    }

    private void seedOrdersAndPayments(Map<String, User> usersMap) {
        String[] usersKeys = {"Diwakar", "Rahul", "Shreya", "Aditi", "Kiran"};

        for (int i = 0; i < usersKeys.length; i++) {
            User user = usersMap.get(usersKeys[i]);
            String restaurantId = "r" + (i + 1);
            String restaurantName = "Partner Kitchen #" + (i + 1);

            Order order = Order.builder()
                    .id("o_" + user.getId())
                    .user(user)
                    .restaurantId(restaurantId)
                    .restaurantName(restaurantName)
                    .totalAmount(new BigDecimal("450.00"))
                    .status(OrderStatus.DELIVERED)
                    .address("Home Address, Bengaluru")
                    .build();

            OrderItem orderItem = OrderItem.builder()
                    .id("oi_" + order.getId())
                    .order(order)
                    .foodItemId("item-" + (i + 1))
                    .itemName("Chef Combo Meal")
                    .quantity(1)
                    .priceAtPurchase(new BigDecimal("360.00"))
                    .build();

            order.getItems().add(orderItem);
            Order savedOrder = orderRepository.save(order);

            Payment payment = Payment.builder()
                    .id("pay_" + savedOrder.getId())
                    .order(savedOrder)
                    .amount(new BigDecimal("450.00"))
                    .paymentMethod(PaymentMethod.UPI)
                    .paymentStatus(PaymentStatus.SUCCESS)
                    .razorpayOrderId("rzp_order_" + savedOrder.getId())
                    .razorpayPaymentId("rzp_pay_" + savedOrder.getId())
                    .transactionTime(LocalDateTime.now())
                    .build();

            paymentRepository.save(payment);
        }
    }
}
