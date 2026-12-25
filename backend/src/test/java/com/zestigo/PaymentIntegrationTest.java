package com.zestigo;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zestigo.dto.*;
import com.zestigo.entity.*;
import com.zestigo.repository.*;
import com.zestigo.security.JwtTokenProvider;
import com.zestigo.service.CartService;
import com.zestigo.service.PaymentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class PaymentIntegrationTest {

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private UserRepository userRepository;

        @Autowired
        private OrderRepository orderRepository;

        @Autowired
        private PaymentRepository paymentRepository;

        @Autowired
        private CartService cartService;

        @Autowired
        private PaymentService paymentService;

        @Autowired
        private JwtTokenProvider jwtTokenProvider;

        @Autowired
        private ObjectMapper objectMapper;

        @Value("${razorpay.key-secret}")
        private String keySecret;

        private User testUserA;
        private User testUserB;
        private String testRestaurantId;
        private String testRestaurantName;
        private String testFoodItemId;
        private String testItemName;
        private BigDecimal testItemPrice;
        private String tokenA;
        private String tokenB;

        @BeforeEach
        public void setup() throws Exception {
                // Setup mock RazorpayClient in PaymentService
                com.razorpay.RazorpayClient mockRzpClient = Mockito.mock(com.razorpay.RazorpayClient.class);
                mockRzpClient.orders = Mockito.mock(com.razorpay.OrderClient.class);
                ReflectionTestUtils.setField(paymentService, "razorpayClient", mockRzpClient);

                // Create Test Users
                testUserA = User.builder()
                                .id(UUID.randomUUID().toString())
                                .name("Aarav A")
                                .email("aarav.a@zestigo.com")
                                .password("password123")
                                .phone("919999999999")
                                .avatar("avatar_a")
                                .role(Role.ROLE_USER)
                                .provider(AuthProvider.LOCAL)
                                .build();
                userRepository.save(testUserA);

                testUserB = User.builder()
                                .id(UUID.randomUUID().toString())
                                .name("Kabir B")
                                .email("kabir.b@zestigo.com")
                                .password("password123")
                                .phone("918888888888")
                                .avatar("avatar_b")
                                .role(Role.ROLE_USER)
                                .provider(AuthProvider.LOCAL)
                                .build();
                userRepository.save(testUserB);

                // Generate Valid JWTs
                tokenA = "Bearer " + jwtTokenProvider.generateToken(testUserA.getEmail());
                tokenB = "Bearer " + jwtTokenProvider.generateToken(testUserB.getEmail());

                // Plain restaurant & item identifiers (decoupled from any Restaurant/FoodItem
                // entity)
                testRestaurantId = "rest-test-001";
                testRestaurantName = "Zestigo Partner Kitchen";
                testFoodItemId = "item-paneer-001";
                testItemName = "Paneer Butter Masala";
                testItemPrice = new BigDecimal("350.00");
        }

        // Helper to calculate Razorpay Signature natively
        private String calculateSignature(String orderId, String paymentId, String secret) throws Exception {
                String data = orderId + "|" + paymentId;
                Mac sha256_HMAC = Mac.getInstance("HmacSHA256");
                SecretKeySpec secret_key = new SecretKeySpec(secret.getBytes("UTF-8"), "HmacSHA256");
                sha256_HMAC.init(secret_key);
                byte[] hash = sha256_HMAC.doFinal(data.getBytes("UTF-8"));
                StringBuilder hexString = new StringBuilder();
                for (byte b : hash) {
                        String hex = Integer.toHexString(0xff & b);
                        if (hex.length() == 1)
                                hexString.append('0');
                        hexString.append(hex);
                }
                return hexString.toString();
        }

        @Test
        public void testFullRazorpayFlow() throws Exception {
                System.out.println("====== STARTING RAZORPAY VERIFICATION TESTS ======");

                // --- TEST CASE 1: Successful Payment ---
                System.out.println("Running Test Case 1: Successful Payment Flow");

                // 1. Add item to user's cart
                cartService.addItemToCart(testUserA.getEmail(), CartRequest.builder()
                                .foodItemId(testFoodItemId)
                                .restaurantId(testRestaurantId)
                                .restaurantName(testRestaurantName)
                                .name(testItemName)
                                .price(testItemPrice)
                                .quantity(2)
                                .build());
                assertFalse(cartService.getCartItems(testUserA.getEmail()).isEmpty());

                // 2. Create the order
                Order order = Order.builder()
                                .id("ORD-TEST-1234")
                                .user(testUserA)
                                .restaurantId(testRestaurantId)
                                .restaurantName(testRestaurantName)
                                .totalAmount(new BigDecimal("740.00"))
                                .status(OrderStatus.PENDING_PAYMENT)
                                .address("12, Koramangala, Bengaluru")
                                .items(new ArrayList<>())
                                .build();

                OrderItem orderItem = OrderItem.builder()
                                .id(UUID.randomUUID().toString())
                                .order(order)
                                .foodItemId(testFoodItemId)
                                .itemName(testItemName)
                                .quantity(2)
                                .priceAtPurchase(testItemPrice)
                                .build();
                order.getItems().add(orderItem);

                orderRepository.save(order);

                Payment payment = Payment.builder()
                                .id(UUID.randomUUID().toString())
                                .order(order)
                                .paymentMethod(PaymentMethod.CARD)
                                .paymentStatus(PaymentStatus.PENDING)
                                .amount(order.getTotalAmount())
                                .currency("INR")
                                .build();
                paymentRepository.save(payment);
                order.setPayment(payment);
                orderRepository.save(order);

                // Mock Razorpay SDK response
                com.razorpay.RazorpayClient mockRzpClient = (com.razorpay.RazorpayClient) ReflectionTestUtils
                                .getField(paymentService, "razorpayClient");
                com.razorpay.Order mockRzpOrder = Mockito.mock(com.razorpay.Order.class);
                Mockito.when(mockRzpOrder.get("id")).thenReturn("order_rzp_mock123");
                Mockito.when(mockRzpClient.orders.create(Mockito.any(org.json.JSONObject.class)))
                                .thenReturn(mockRzpOrder);

                // 3. Initiate payment order
                CreatePaymentOrderRequest createReq = new CreatePaymentOrderRequest(order.getId());
                String createJson = objectMapper.writeValueAsString(createReq);

                MvcResult createResult = mockMvc.perform(post("/api/payments/create-order")
                                .header("Authorization", tokenA)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(createJson))
                                .andExpect(status().isOk())
                                .andReturn();

                CreatePaymentOrderResponse createResp = objectMapper.readValue(
                                createResult.getResponse().getContentAsString(), CreatePaymentOrderResponse.class);
                assertEquals("order_rzp_mock123", createResp.getRazorpayOrderId());
                assertEquals(74000, createResp.getAmount());

                Payment savedPayment = paymentRepository.findByRazorpayOrderId("order_rzp_mock123")
                                .orElseThrow(() -> new AssertionError("Payment record not found in database"));
                assertEquals(PaymentStatus.PENDING, savedPayment.getPaymentStatus());
                assertEquals("order_rzp_mock123", savedPayment.getRazorpayOrderId());

                // 4. Verify payment with valid signature
                String mockPaymentId = "pay_rzp_mock999";
                String mockSignature = calculateSignature("order_rzp_mock123", mockPaymentId, keySecret);

                VerifyPaymentRequest verifyReq = new VerifyPaymentRequest("order_rzp_mock123", mockPaymentId,
                                mockSignature);
                String verifyJson = objectMapper.writeValueAsString(verifyReq);

                MvcResult verifyResult = mockMvc.perform(post("/api/payments/verify")
                                .header("Authorization", tokenA)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(verifyJson))
                                .andExpect(status().isOk())
                                .andReturn();

                PaymentDto verifiedPayment = objectMapper.readValue(verifyResult.getResponse().getContentAsString(),
                                PaymentDto.class);
                assertEquals("SUCCESS", verifiedPayment.getPaymentStatus().name());
                assertEquals(mockPaymentId, verifiedPayment.getRazorpayPaymentId());

                Payment finalPayment = paymentRepository.findById(savedPayment.getId()).orElse(null);
                assertNotNull(finalPayment);
                assertEquals(PaymentStatus.SUCCESS, finalPayment.getPaymentStatus());
                assertEquals(OrderStatus.CONFIRMED, finalPayment.getOrder().getStatus());
                assertTrue(cartService.getCartItems(testUserA.getEmail()).isEmpty(),
                                "Cart should be cleared after successful verification");

                System.out.println(
                                "Test Case 1 Passed: Payment SUCCESS, Order placed, Cart cleared, DB fields correct.");

                // --- TEST CASE 2 & 3: Payment Failure & User Modal Dismiss ---
                System.out.println("Running Test Case 2 & 3: Failure & Cancel Flows");

                Order failOrder = Order.builder()
                                .id("ORD-TEST-FAIL")
                                .user(testUserA)
                                .restaurantId(testRestaurantId)
                                .restaurantName(testRestaurantName)
                                .totalAmount(new BigDecimal("350.00"))
                                .status(OrderStatus.PENDING_PAYMENT)
                                .address("12, Koramangala, Bengaluru")
                                .items(new ArrayList<>())
                                .build();
                orderRepository.save(failOrder);

                Payment failPayment = Payment.builder()
                                .id(UUID.randomUUID().toString())
                                .order(failOrder)
                                .paymentMethod(PaymentMethod.CARD)
                                .paymentStatus(PaymentStatus.PENDING)
                                .amount(failOrder.getTotalAmount())
                                .currency("INR")
                                .build();
                paymentRepository.save(failPayment);
                failOrder.setPayment(failPayment);
                orderRepository.save(failOrder);

                com.razorpay.Order mockRzpOrderFail = Mockito.mock(com.razorpay.Order.class);
                Mockito.when(mockRzpOrderFail.get("id")).thenReturn("order_rzp_fail456");
                Mockito.when(mockRzpClient.orders.create(Mockito.any(org.json.JSONObject.class)))
                                .thenReturn(mockRzpOrderFail);

                mockMvc.perform(post("/api/payments/create-order")
                                .header("Authorization", tokenA)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper
                                                .writeValueAsString(new CreatePaymentOrderRequest(failOrder.getId()))))
                                .andExpect(status().isOk());

                PaymentFailureRequest failReq = new PaymentFailureRequest("order_rzp_fail456",
                                "Payment cancelled by user");
                mockMvc.perform(post("/api/payments/failure")
                                .header("Authorization", tokenA)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(failReq)))
                                .andExpect(status().isOk());

                Payment updatedFailPayment = paymentRepository.findByRazorpayOrderId("order_rzp_fail456").orElse(null);
                assertNotNull(updatedFailPayment);
                assertEquals(PaymentStatus.FAILED, updatedFailPayment.getPaymentStatus());

                System.out.println("Test Case 2 & 3 Passed: Payment is recorded as FAILED on cancellations.");

                // --- TEST CASE 4: Duplicate Verification Test ---
                mockMvc.perform(post("/api/payments/verify")
                                .header("Authorization", tokenA)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(verifyJson))
                                .andExpect(status().isOk());

                List<Payment> dupCheck = paymentRepository.findByOrderUserIdOrderByCreatedAtDesc(testUserA.getId());
                long count = dupCheck.stream().filter(p -> "order_rzp_mock123".equals(p.getRazorpayOrderId())).count();
                assertEquals(1, count, "There should be exactly one payment record for the Razorpay order");

                // --- TEST CASE 5: Unauthorized Access Test ---
                mockMvc.perform(post("/api/payments/verify")
                                .header("Authorization", tokenB)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(verifyJson))
                                .andExpect(status().isBadRequest());

                // --- TEST CASE 6: Payment History Test ---
                MvcResult historyResult = mockMvc.perform(get("/api/payments/history")
                                .header("Authorization", tokenA))
                                .andExpect(status().isOk())
                                .andReturn();

                List<PaymentDto> history = objectMapper.readValue(
                                historyResult.getResponse().getContentAsString(),
                                objectMapper.getTypeFactory().constructCollectionType(List.class, PaymentDto.class));

                assertTrue(history.size() >= 2);
                assertTrue(history.stream().anyMatch(p -> p.getPaymentStatus() == PaymentStatus.SUCCESS));
                assertTrue(history.stream().anyMatch(p -> p.getPaymentStatus() == PaymentStatus.FAILED));
        }

        @Test
        public void testWebhookFlow() throws Exception {
                System.out.println("====== STARTING RAZORPAY WEBHOOK TESTS ======");

                cartService.addItemToCart(testUserB.getEmail(), CartRequest.builder()
                                .foodItemId(testFoodItemId)
                                .restaurantId(testRestaurantId)
                                .restaurantName(testRestaurantName)
                                .name(testItemName)
                                .price(testItemPrice)
                                .quantity(1)
                                .build());
                assertFalse(cartService.getCartItems(testUserB.getEmail()).isEmpty());

                Order order = Order.builder()
                                .id("ORD-TEST-WEBHOOK")
                                .user(testUserB)
                                .restaurantId(testRestaurantId)
                                .restaurantName(testRestaurantName)
                                .totalAmount(new BigDecimal("390.00"))
                                .status(OrderStatus.PENDING_PAYMENT)
                                .address("12, Work, Bengaluru")
                                .items(new ArrayList<>())
                                .build();

                OrderItem orderItem = OrderItem.builder()
                                .id(UUID.randomUUID().toString())
                                .order(order)
                                .foodItemId(testFoodItemId)
                                .itemName(testItemName)
                                .quantity(1)
                                .priceAtPurchase(testItemPrice)
                                .build();
                order.getItems().add(orderItem);
                orderRepository.save(order);

                Payment payment = Payment.builder()
                                .id(UUID.randomUUID().toString())
                                .order(order)
                                .razorpayOrderId("order_rzp_webhook789")
                                .paymentMethod(PaymentMethod.CARD)
                                .paymentStatus(PaymentStatus.PENDING)
                                .amount(order.getTotalAmount())
                                .currency("INR")
                                .build();
                paymentRepository.save(payment);
                order.setPayment(payment);
                orderRepository.save(order);

                String webhookSecret = (String) org.springframework.test.util.ReflectionTestUtils
                                .getField(paymentService, "webhookSecret");

                String webhookPayload = "{"
                                + "\"entity\":\"event\","
                                + "\"account_id\":\"acc_mock123\","
                                + "\"event\":\"order.paid\","
                                + "\"contains\":[\"order\",\"payment\"],"
                                + "\"payload\":{"
                                + "  \"order\":{"
                                + "    \"entity\":{"
                                + "      \"id\":\"order_rzp_webhook789\","
                                + "      \"amount\":39000,"
                                + "      \"currency\":\"INR\","
                                + "      \"receipt\":\"ORD-TEST-WEBHOOK\","
                                + "      \"status\":\"paid\""
                                + "    }"
                                + "  },"
                                + "  \"payment\":{"
                                + "    \"entity\":{"
                                + "      \"id\":\"pay_rzp_webhook789\","
                                + "      \"amount\":39000,"
                                + "      \"currency\":\"INR\","
                                + "      \"order_id\":\"order_rzp_webhook789\""
                                + "    }"
                                + "  }"
                                + "}"
                                + "}";

                Mac sha256_HMAC = Mac.getInstance("HmacSHA256");
                SecretKeySpec secret_key = new SecretKeySpec(webhookSecret.getBytes("UTF-8"), "HmacSHA256");
                sha256_HMAC.init(secret_key);
                byte[] hash = sha256_HMAC.doFinal(webhookPayload.getBytes("UTF-8"));
                StringBuilder hexString = new StringBuilder();
                for (byte b : hash) {
                        String hex = Integer.toHexString(0xff & b);
                        if (hex.length() == 1)
                                hexString.append('0');
                        hexString.append(hex);
                }
                String validSignature = hexString.toString();

                mockMvc.perform(post("/api/payments/webhook")
                                .header("X-Razorpay-Signature", validSignature)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(webhookPayload))
                                .andExpect(status().isOk());

                Payment finalPayment = paymentRepository.findByRazorpayOrderId("order_rzp_webhook789").orElse(null);
                assertNotNull(finalPayment);
                assertEquals(PaymentStatus.SUCCESS, finalPayment.getPaymentStatus());
                assertEquals("pay_rzp_webhook789", finalPayment.getRazorpayPaymentId());
                assertEquals(OrderStatus.CONFIRMED, finalPayment.getOrder().getStatus());
                assertTrue(cartService.getCartItems(testUserB.getEmail()).isEmpty(),
                                "Cart should be cleared after successful webhook verification");

                mockMvc.perform(post("/api/payments/webhook")
                                .header("X-Razorpay-Signature", "invalid_signature_here")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(webhookPayload))
                                .andExpect(status().isBadRequest());
        }
}
