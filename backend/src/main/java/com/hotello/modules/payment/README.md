# Payment Module

## Mục đích
Xử lý thanh toán cho bookings.

## Tables:
- Payment (Thanh toán)
- History (Lịch sử giao dịch)
- Coupon (Mã giảm giá/voucher)

## Cấu trúc:
```
payment/
├── controller/
│   └── PaymentController.java      # REST endpoints cho payment
├── service/
│   ├── PaymentService.java
│   ├── PaymentServiceImpl.java
│   └── PaymentGatewayService.java  # Tích hợp payment gateway
├── repository/
│   ├── PaymentRepository.java      # JPA Repository
│   └── TransactionRepository.java  # Transaction history
├── model/
│   ├── Payment.java                # Payment entity
│   ├── History.java                # History entity (lịch sử giao dịch)
│   └── Coupon.java                 # Coupon entity (mã giảm giá)
├── dto/
│   ├── request/
│   │   ├── PaymentCreateRequest.java
│   │   ├── PaymentConfirmRequest.java
│   │   └── RefundRequest.java
│   └── response/
│       ├── PaymentResponse.java
│       └── TransactionResponse.java
└── mapper/
    ├── PaymentMapper.java
    └── TransactionMapper.java
```

## Chức năng chính:
- Tạo payment cho booking
- Xử lý thanh toán (credit card, e-wallet, etc.)
- Xác nhận payment
- Hoàn tiền (refund)
- Lưu lịch sử transactions
- Webhook handler từ payment gateway

## API Endpoints:
- `POST /api/v1/payments` - Tạo payment mới
- `GET /api/v1/payments/{id}` - Chi tiết payment
- `POST /api/v1/payments/{id}/confirm` - Xác nhận payment
- `POST /api/v1/payments/{id}/refund` - Hoàn tiền
- `GET /api/v1/payments/booking/{bookingId}` - Payment của booking
- `POST /api/v1/payments/webhook` - Webhook từ payment gateway

## Payment Gateways:
- VNPay
- MoMo
- ZaloPay
- Stripe (international)

## Business Logic:
- Validate payment amount
- Xử lý payment status (pending, completed, failed, refunded)
- Security và encryption
- Webhook verification
