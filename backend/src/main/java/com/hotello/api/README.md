# API Package

## Mục đích
Quản lý API routing, versioning và các controller đặc biệt không thuộc module cụ thể nào.

## Cấu trúc:
```
api/
├── v1/                 # API version 1
│   └── ApiRouter.java # Tổng hợp tất cả routes v1
├── v2/                 # API version 2 (future)
└── controller/         # Global controllers
    ├── HealthController.java    # Health check endpoint
    └── AuthController.java      # Authentication endpoints
```

## Tương đương Django:
- **ApiRouter.java** ≈ Django's main `urls.py` với `include()`
- Tổng hợp URLs từ tất cả modules

## Ví dụ:
```java
// Base path cho tất cả API v1: /api/v1/
@RestController
@RequestMapping("/api/v1")
public class ApiRouter {
    // Định nghĩa base paths cho từng module
}
```

## Global Controllers:
- **HealthController**: `/api/health` - Kiểm tra server status
- **AuthController**: `/api/auth/*` - Login, logout, refresh token
