# Config Package

## Mục đích
Chứa các class cấu hình cho Spring Boot application.

## Các file thường có:
- **SecurityConfig.java**: Cấu hình Spring Security (authentication, authorization)
- **DatabaseConfig.java**: Cấu hình database connection, JPA
- **WebConfig.java**: Cấu hình CORS, interceptors, message converters
- **SwaggerConfig.java**: Cấu hình API documentation (Swagger/OpenAPI)
- **RedisConfig.java**: Cấu hình Redis cache (nếu dùng)

## Ví dụ:
```java
@Configuration
public class SecurityConfig {
    // Spring Security configuration
}
```
