# Android Client - Hotello Mobile App

## 📱 Cấu trúc Project

```
android-client/
├── app/
│   └── src/
│       └── main/
│           ├── java/com/hotello/
│           │   ├── HotelloApplication.java        # Application class
│           │   │
│           │   ├── data/                          # Data Layer
│           │   │   ├── api/                       # API Services (Retrofit)
│           │   │   │   ├── ApiClient.java
│           │   │   │   ├── ApiService.java
│           │   │   │   ├── AuthService.java
│           │   │   │   ├── HotelService.java
│           │   │   │   └── BookingService.java
│           │   │   ├── model/                     # Data Models (POJOs)
│           │   │   │   ├── request/              # Request DTOs
│           │   │   │   └── response/             # Response DTOs
│           │   │   ├── repository/                # Business Logic
│           │   │   │   ├── AuthRepository.java
│           │   │   │   ├── HotelRepository.java
│           │   │   │   └── BookingRepository.java
│           │   │   └── local/                     # Local Storage
│           │   │       └── SharedPrefsManager.java
│           │   │
│           │   ├── ui/                            # UI Layer
│           │   │   ├── activity/                  # Activities (Screens)
│           │   │   ├── fragment/                  # Fragments
│           │   │   ├── adapter/                   # RecyclerView Adapters
│           │   │   ├── viewholder/                # ViewHolders
│           │   │   └── dialog/                    # Custom Dialogs
│           │   │
│           │   ├── viewmodel/                     # ViewModels (State Management)
│           │   │
│           │   └── utils/                         # Utility Classes
│           │
│           └── res/                               # Resources
│               ├── layout/                        # XML Layouts
│               ├── drawable/                      # Images, Icons, Shapes
│               ├── values/                        # Colors, Strings, Styles
│               └── menu/                          # Menu Resources
│
└── README.md
```

## 🚀 Getting Started

### 1. Open Project in Android Studio
1. Mở Android Studio
2. File → Open → Chọn thư mục `android-client`
3. Đợi Gradle sync

### 2. Cấu hình Build
Xem file `build.gradle` để thêm dependencies cần thiết

### 3. Tạo Project trong Android Studio (Nếu chưa có)
1. New Project → Empty Activity
2. Language: Java
3. Package name: com.hotello
4. Minimum SDK: API 24

## 📦 Dependencies (sẽ thêm vào build.gradle)

```gradle
dependencies {
    // AndroidX
    implementation 'androidx.appcompat:appcompat:1.6.1'
    implementation 'com.google.android.material:material:1.10.0'
    
    // Networking
    implementation 'com.squareup.retrofit2:retrofit:2.9.0'
    implementation 'com.squareup.retrofit2:converter-gson:2.9.0'
    
    // Image Loading
    implementation 'com.github.bumptech.glide:glide:4.16.0'
    
    // ViewModel & LiveData
    implementation 'androidx.lifecycle:lifecycle-viewmodel:2.6.2'
    implementation 'androidx.lifecycle:lifecycle-livedata:2.6.2'
    
    // RecyclerView
    implementation 'androidx.recyclerview:recyclerview:1.3.2'
}
```

## 🔗 Kết nối với Backend

Backend API: `http://10.0.2.2:8080/` (Android Emulator)

Hoặc `http://YOUR_IP:8080/` (Real Device)

## 📚 Tài liệu tham khảo

Xem file [ANDROID_CLIENT_JAVA_GUIDE.md](../ANDROID_CLIENT_JAVA_GUIDE.md) trong thư mục gốc project để có hướng dẫn chi tiết.

## 📝 TODO

- [ ] Setup Retrofit API Client
- [ ] Tạo Models (User, Hotel, Booking, etc.)
- [ ] Implement Authentication
- [ ] Create Hotel List & Detail screens
- [ ] Implement Booking flow
- [ ] Add Image loading với Glide
- [ ] Implement local caching
