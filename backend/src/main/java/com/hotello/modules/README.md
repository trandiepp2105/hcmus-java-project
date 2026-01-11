# Modules Package

## Mục đích
Chứa tất cả các business modules (apps) của application, mỗi module quản lý một domain cụ thể.

## Cấu trúc mỗi Module:

```
module_name/
├── README.md              # Mô tả module
├── controller/            # REST Controllers (Views trong Django)
├── service/              # Business logic layer
├── repository/           # Data access layer (Models trong Django)
├── model/                # Entity classes (Database tables)
├── dto/                  # Data Transfer Objects (Serializers trong Django)
│   ├── request/         # Request DTOs từ client
│   └── response/        # Response DTOs trả về client
└── mapper/              # Convert Entity <-> DTO
```

## Các Module trong Project:

### 1. **user/** - User Management
- Quản lý người dùng (đăng ký, profile, roles)
- Authentication và authorization
- Tables: User, Role, UserRole
- Endpoints: `/api/v1/users/*`

### 2. **partner/** - Partner Management
- Quản lý đối tác (chủ khách sạn)
- Đăng ký, xác minh partner
- Tables: Partner, PartnerAddress
- Endpoints: `/api/v1/partners/*`

### 3. **address/** - Address Management (Shared Module)
- Quản lý địa chỉ hành chính
- Tỉnh/Thành phố, Phường/Xã
- Tables: Province, Ward
- Endpoints: `/api/v1/provinces/*`, `/api/v1/wards/*`

### 4. **hotel/** - Hotel Management
- Quản lý thông tin khách sạn, phòng
- Tìm kiếm, filter hotels
- Tables: Hotel, Room, RoomType, RoomImage
- Endpoints: `/api/v1/hotels/*`

### 5. **booking/** - Booking Management
- Quản lý đặt phòng
- Xác nhận, hủy booking
- Tables: Order, OrderItem
- Endpoints: `/api/v1/bookings/*`

### 6. **payment/** - Payment Management
- Xử lý thanh toán
- Payment gateway integration
- Tables: Payment, History, Coupon
- Endpoints: `/api/v1/payments/*`

## Quy tắc:
1. Mỗi module độc lập, có thể hoạt động riêng
2. Module không phụ thuộc trực tiếp vào module khác (dùng service interface)
3. Mỗi module có README.md riêng giải thích chi tiết
