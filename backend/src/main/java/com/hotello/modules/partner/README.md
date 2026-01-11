# Partner Module

## Mục đích
Quản lý đối tác (Partner) - những người/công ty cung cấp khách sạn trên nền tảng.

## Cấu trúc:
```
partner/
├── controller/
│   └── PartnerController.java      # REST endpoints cho partner
├── service/
│   ├── PartnerService.java
│   └── PartnerServiceImpl.java
├── repository/
│   ├── PartnerRepository.java      # JPA Repository cho Partner
│   └── PartnerAddressRepository.java
├── model/
│   ├── Partner.java                # Partner entity
│   └── PartnerAddress.java         # Partner address entity
├── dto/
│   ├── request/
│   │   ├── PartnerRegistrationRequest.java
│   │   ├── PartnerUpdateRequest.java
│   │   └── PartnerAddressRequest.java
│   └── response/
│       ├── PartnerResponse.java
│       └── PartnerDetailResponse.java
└── mapper/
    ├── PartnerMapper.java
    └── PartnerAddressMapper.java
```

## Chức năng chính:
- Đăng ký làm partner
- Cập nhật thông tin partner
- Xác minh partner (verification)
- Quản lý địa chỉ partner
- Xem danh sách hotels của partner
- Thống kê doanh thu của partner
- Phân quyền partner

## API Endpoints:
- `POST /api/v1/partners/register` - Đăng ký partner mới
- `GET /api/v1/partners/{id}` - Chi tiết partner
- `PUT /api/v1/partners/{id}` - Cập nhật partner
- `DELETE /api/v1/partners/{id}` - Xóa partner
- `GET /api/v1/partners` - Danh sách partners (admin only)
- `POST /api/v1/partners/{id}/verify` - Xác minh partner (admin)
- `GET /api/v1/partners/{id}/hotels` - Hotels của partner
- `GET /api/v1/partners/{id}/statistics` - Thống kê của partner
- `POST /api/v1/partners/{id}/addresses` - Thêm địa chỉ
- `GET /api/v1/partners/me` - Thông tin partner hiện tại (logged in)

## Quan hệ với modules khác:
- **User Module**: Partner là một User với role "PARTNER"
- **Hotel Module**: Partner owns nhiều Hotels (One-to-Many)
- **Address Module**: PartnerAddress sử dụng Ward từ Address module
- **Payment Module**: Partner nhận payment từ bookings

## Cấu trúc dữ liệu:
```
Partner
├── id
├── userId (FK to User)
├── businessName
├── taxCode
├── phone
├── email
├── isVerified
├── verificationDate
├── status (PENDING, VERIFIED, REJECTED, SUSPENDED)
└── List<PartnerAddress> addresses

PartnerAddress
├── id
├── partnerId (FK to Partner)
├── wardId (FK to Ward)
├── street
├── isPrimary
└── addressType (OFFICE, WAREHOUSE, etc.)
```

## Partner Status:
- **PENDING**: Đang chờ xác minh
- **VERIFIED**: Đã xác minh, có thể hoạt động
- **REJECTED**: Bị từ chối
- **SUSPENDED**: Bị tạm ngưng hoạt động

## Business Logic:
- Partner phải được verify trước khi có thể tạo hotels
- Chỉ admin mới có thể verify/reject partners
- Partner có thể quản lý hotels của mình
- Partner có thể xem thống kê bookings và revenue
