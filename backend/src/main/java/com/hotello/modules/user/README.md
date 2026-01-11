# User Module

## Mục đích
Quản lý người dùng, authentication và authorization.

## Cấu trúc:
```
user/
├── controller/
│   └── UserController.java          # REST endpoints cho user
├── service/
│   ├── UserService.java            # Interface
│   └── UserServiceImpl.java        # Implementation
├── repository/
│   └── UserRepository.java         # JPA Repository
├── model/
│   └── User.java                   # User entity (table)
├── dto/
│   ├── request/
│   │   ├── UserRegistrationRequest.java
│   │   ├── UserUpdateRequest.java
│   │   └── ChangePasswordRequest.java
│   └── response/
│       └── UserResponse.java       # User data trả về client
└── mapper/
    └── UserMapper.java             # Convert User <-> UserResponse
```

## Chức năng chính:
- Đăng ký user mới
- Cập nhật profile
- Đổi password
- Quản lý roles/permissions
- Get user by ID

## API Endpoints:
- `POST /api/v1/users` - Tạo user mới
- `GET /api/v1/users/{id}` - Lấy thông tin user
- `PUT /api/v1/users/{id}` - Cập nhật user
- `DELETE /api/v1/users/{id}` - Xóa user
- `GET /api/v1/users` - Danh sách users (có phân trang)

## Mapping với Django:
- **model/User.java** = `models.py` với User model
- **repository/UserRepository.java** = Django ORM queries
- **controller/UserController.java** = `views.py`
- **dto/request & response** = `serializers.py`
