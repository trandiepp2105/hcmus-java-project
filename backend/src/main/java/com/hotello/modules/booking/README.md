# Booking Module

## Mục đích
Quản lý đặt phòng khách sạn (Order và OrderItem).

## Tables:
- Order (Đơn đặt phòng)
- OrderItem (Chi tiết đơn hàng - phòng nào, ngày nào)

## Cấu trúc:
```
booking/
├── controller/
│   └── BookingController.java      # REST endpoints cho booking
├── service/
│   ├── BookingService.java
│   └── BookingServiceImpl.java
├── repository/
│   └── BookingRepository.java      # JPA Repository
├── model/
│   ├── Order.java                  # Order entity (đơn đặt phòng)
│   └── OrderItem.java              # OrderItem entity (chi tiết đơn)
├── dto/
│   ├── request/
│   │   ├── BookingCreateRequest.java
│   │   ├── BookingUpdateRequest.java
│   │   └── BookingCancelRequest.java
│   └── response/
│       ├── BookingResponse.java
│       └── BookingDetailResponse.java
└── mapper/
    └── BookingMapper.java
```

## Chức năng chính:
- Tạo booking mới
- Xem chi tiết booking
- Cập nhật booking
- Hủy booking
- Xác nhận booking
- Lấy lịch sử bookings của user
- Check tình trạng phòng (available/booked)

## API Endpoints:
- `POST /api/v1/bookings` - Tạo booking mới
- `GET /api/v1/bookings/{id}` - Chi tiết booking
- `PUT /api/v1/bookings/{id}` - Cập nhật booking
- `DELETE /api/v1/bookings/{id}` - Hủy booking
- `GET /api/v1/bookings/user/{userId}` - Lịch sử booking của user
- `POST /api/v1/bookings/{id}/confirm` - Xác nhận booking
- `GET /api/v1/bookings/check-availability` - Kiểm tra phòng trống

## Business Logic:
- Validate ngày check-in/check-out
- Kiểm tra tình trạng phòng
- Tính toán giá tiền
- Tích hợp với Payment module
