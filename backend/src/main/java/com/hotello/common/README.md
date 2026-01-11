# Common Package

## Mục đích
Chứa các class, utility, constant được dùng chung cho toàn bộ application.

## Cấu trúc:
```
common/
├── exception/           # Custom exceptions
├── util/               # Utility classes
├── constant/           # Constants (enums, static values)
└── response/           # Standardized API response formats
```

## Các thành phần:

### exception/
- **GlobalExceptionHandler.java**: Xử lý exceptions toàn cục
- **ResourceNotFoundException.java**: Custom exception khi không tìm thấy resource
- **BadRequestException.java**: Custom exception cho invalid request

### util/
- **DateUtil.java**: Xử lý date/time
- **StringUtil.java**: Xử lý string
- **ValidationUtil.java**: Validation helpers

### constant/
- **AppConstants.java**: Application constants
- **ErrorCode.java**: Error code definitions
- **Role.java**: User roles enum

### response/
- **ApiResponse.java**: Standardized response format
- **PageResponse.java**: Paginated response format
