# Hotel Module

## Mục đích
Quản lý thông tin khách sạn, phòng và tiện nghi.

## Tables:
- Hotel
- Room
- RoomType
- RoomImage

## Cấu trúc:
```
hotel/
├── controller/
│   ├── HotelController.java        # REST endpoints cho hotel
│   └── RoomController.java         # REST endpoints cho room
├── service/
│   ├── HotelService.java
│   ├── HotelServiceImpl.java
│   ├── RoomService.java
│   └── RoomServiceImpl.java
├── repository/
│   ├── HotelRepository.java        # JPA Repository cho Hotel
│   └── RoomRepository.java         # JPA Repository cho Room
├── model/
│   ├── Hotel.java                  # Hotel entity
│   ├── Room.java                   # Room entity
│   ├── RoomType.java               # RoomType entity
│   └── RoomImage.java              # RoomImage entity
├── dto/
│   ├── request/
│   │   ├── HotelCreateRequest.java
│   │   ├── HotelUpdateRequest.java
│   │   ├── RoomCreateRequest.java
│   │   └── HotelSearchRequest.java
│   └── response/
│       ├── HotelResponse.java
│       ├── HotelDetailResponse.java
│       └── RoomResponse.java
└── mapper/
    ├── HotelMapper.java
    └── RoomMapper.java
```

## Chức năng chính:
- CRUD hotels (chỉ partner được tạo/sửa hotel của mình)
- CRUD rooms
- CRUD room types
- Upload và quản lý room images
- Tìm kiếm hotels (theo location, price, rating)
- Filter và sort
- Xem chi tiết hotel với rooms available

## API Endpoints:
- `POST /api/v1/hotels` - Tạo hotel mới
- `GET /api/v1/hotels/{id}` - Chi tiết hotel
- `PUT /api/v1/hotels/{id}` - Cập nhật hotel
- `DELETE /api/v1/hotels/{id}` - Xóa hotel
- `GET /api/v1/hotels` - Tìm kiếm hotels (có filter, pagination)
- `GET /api/v1/hotels/{hotelId}/rooms` - Danh sách phòng của hotel
- `POST /api/v1/hotels/{hotelId}/rooms` - Thêm phòng mới
