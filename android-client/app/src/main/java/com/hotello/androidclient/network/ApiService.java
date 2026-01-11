package com.hotello.androidclient.network;

import com.hotello.androidclient.dto.auth.LoginRequest;
import com.hotello.androidclient.dto.auth.LoginResponse;
import com.hotello.androidclient.dto.auth.RegisterRequest;
import com.hotello.androidclient.dto.address.ProvinceResponse;
import com.hotello.androidclient.dto.address.WardResponse;
import com.hotello.androidclient.dto.goong.AddressSuggestion;
import com.hotello.androidclient.dto.otp.OtpRequest;
import com.hotello.androidclient.dto.otp.OtpResponse;
import com.hotello.androidclient.dto.otp.OtpVerifyRequest;
import com.hotello.androidclient.dto.partner.PartnerResponse;
import com.hotello.androidclient.dto.room.RoomResponse;
import com.hotello.androidclient.dto.response.ApiResponse;
import com.hotello.androidclient.dto.response.PageResponse;
import com.hotello.androidclient.dto.response.ResponseData;
import com.hotello.androidclient.model.user.CreateUserRequest;
import com.hotello.androidclient.model.user.UserResponse;
import com.hotello.androidclient.dto.booking.PriceCalculationRequest;
import com.hotello.androidclient.dto.booking.PriceCalculationResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

/**
 * Retrofit API Service interface for Hotello Backend
 * 
 * This interface defines all API endpoints for the application.
 * Retrofit will automatically implement this interface at runtime.
 * 
 * Base URL: http://10.0.2.2:8080 (configured in ApiClient for emulator)
 * 
 * @author Hotello Android Team
 * @version 2.0
 */
public interface ApiService {

        // ==================== AUTH APIs ====================

        /**
         * Login with email and password
         * Endpoint: POST /api/auth/login
         */
        @POST("api/auth/login")
        Call<ApiResponse<LoginResponse>> login(@Body LoginRequest request);

        /**
         * Register new user account
         * Endpoint: POST /api/v1/users
         */
        @POST("api/v1/users")
        Call<UserResponse> register(@Body RegisterRequest request);

        // ==================== OTP APIs ====================

        /**
         * Generate OTP and send to email
         * Endpoint: POST /api/otp/generate
         */
        @POST("api/otp/generate")
        Call<OtpResponse> generateOtp(
                        @Body OtpRequest request);

        /**
         * Verify OTP code
         * Endpoint: POST /api/otp/verify
         */
        @POST("api/otp/verify")
        Call<OtpResponse> verifyOtp(
                        @Body OtpVerifyRequest request);

        /**
         * Verify user account after OTP verification
         * Endpoint: POST /api/v1/users/{userId}/verify
         */
        @POST("api/v1/users/{userId}/verify")
        Call<Void> verifyUser(@Path("userId") Integer userId);

        /**
         * Logout current user
         * Endpoint: POST /api/auth/logout
         */
        @POST("api/auth/logout")
        Call<ApiResponse<Void>> logout();

        // ==================== USER APIs ====================

        /**
         * Create a new user account
         * Endpoint: POST /api/v1/users
         */
        @POST("api/v1/users")
        Call<UserResponse> createUser(@Body CreateUserRequest request);

        /**
         * Get all users in the system
         * Endpoint: GET /api/v1/users
         */
        @GET("api/v1/users")
        Call<List<UserResponse>> getAllUsers();

        /**
         * Get a specific user by their ID
         * Endpoint: GET /api/v1/users/{id}
         */
        @GET("api/v1/users/{id}")
        Call<UserResponse> getUserById(@Path("id") Long id);

        /**
         * Get a specific user by their username
         * Endpoint: GET /api/v1/users/username/{username}
         */
        @GET("api/v1/users/username/{username}")
        Call<UserResponse> getUserByUsername(@Path("username") String username);

        // ==================== PARTNER (HOTEL) APIs ====================

        /**
         * Get all partners (hotels)
         * Endpoint: GET /api/v1/partners
         * 
         * @param status Optional status filter (ACTIVE, PENDING, etc.)
         */
        @GET("api/v1/partners")
        Call<List<PartnerResponse>> getAllPartners(@Query("status") String status);

        /**
         * /**
         * Search partners by location with room pricing
         * Endpoint: GET /api/v1/partners/search
         */
        @GET("api/v1/partners/search")
        Call<List<PartnerResponse>> searchPartners(
                        @Query("province") String province,
                        @Query("district") String district,
                        @Query("status") String status,
                        @Query("guestCount") Integer guestCount,
                        @Query("nights") Integer nights);

        /**
         * Get partner by ID
         * Endpoint: GET /api/v1/partners/{id}
         */
        @GET("api/v1/partners/{id}")
        Call<PartnerResponse> getPartnerById(@Path("id") Integer id);

        // ==================== ROOM APIs ====================

        /**
         * Get all rooms with optional filters and pagination
         * Endpoint: GET /api/v1/hotels/rooms
         */
        @GET("api/v1/hotels/rooms")
        Call<ResponseData<PageResponse<List<RoomResponse>>>> getAllRooms(
                        @Query("floor") Integer floor,
                        @Query("number") String number,
                        @Query("pageNo") int pageNo,
                        @Query("pageSize") int pageSize);

        /**
         * Get room by ID
         * Endpoint: GET /api/v1/hotels/rooms/{id}
         */
        @GET("api/v1/hotels/rooms/{id}")
        Call<ResponseData<RoomResponse>> getRoomById(@Path("id") Integer id);

        /**
         * Get all rooms by partner/hotel ID
         * Endpoint: GET /api/v1/partners/{partnerId}/rooms
         */
        @GET("api/v1/partners/{partnerId}/rooms")
        Call<List<RoomResponse>> getRoomsByPartnerId(@Path("partnerId") Integer partnerId);

        /**
         * Get all reviews by partner/hotel ID
         * Endpoint: GET /api/reviews/partner/{partnerId}
         */
        @GET("api/reviews/partner/{partnerId}")
        Call<List<com.hotello.androidclient.dto.review.ReviewResponse>> getReviewsByPartnerId(
                        @Path("partnerId") Integer partnerId);

        /**
         * Get review statistics by partner/hotel ID
         * Endpoint: GET /api/reviews/partner/{partnerId}/statistics
         */
        @GET("api/reviews/partner/{partnerId}/statistics")
        Call<com.hotello.androidclient.dto.review.ReviewStatisticsResponse> getReviewStatistics(
                        @Path("partnerId") Integer partnerId);

        /**
         * Get paginated reviews by partner/hotel ID
         * Endpoint: GET /api/reviews/partner/{partnerId}/paginated
         */
        @GET("api/reviews/partner/{partnerId}/paginated")
        Call<com.hotello.androidclient.dto.review.PageResponse<com.hotello.androidclient.dto.review.ReviewResponse>> getReviewsPaginated(
                        @Path("partnerId") Integer partnerId,
                        @Query("page") int page,
                        @Query("size") int size);

        /**
         * Get all room types by partner/hotel ID with availability info
         * Endpoint: GET /api/v1/partners/{partnerId}/room-types
         */
        @GET("api/v1/partners/{partnerId}/room-types")
        Call<List<com.hotello.androidclient.dto.roomtype.RoomTypeResponse>> getRoomTypesByPartnerId(
                        @Path("partnerId") Integer partnerId,
                        @Query("guestCount") Integer guestCount,
                        @Query("nights") Integer nights);

        /**
         * Get room type detail by ID
         * Endpoint: GET /api/v1/hotels/room-types/{id}
         */
        @GET("api/v1/hotels/room-types/{id}")
        Call<ResponseData<com.hotello.androidclient.dto.roomtype.RoomTypeResponse>> getRoomTypeById(
                        @Path("id") Integer id);

        /**
         * Get all images by partner/hotel ID
         * Endpoint: GET /api/v1/partners/{partnerId}/images
         */
        @GET("api/v1/partners/{partnerId}/images")
        Call<List<String>> getPartnerImages(@Path("partnerId") Integer partnerId);

        // ==================== ADDRESS APIs ====================

        /**
         * Get all provinces
         * Endpoint: GET /api/v1/provinces
         */
        @GET("api/v1/provinces")
        Call<ResponseData<PageResponse<List<ProvinceResponse>>>> getProvinces(
                        @Query("pageNo") int pageNo,
                        @Query("pageSize") int pageSize);

        /**
         * Get wards by province ID
         * Endpoint: GET /api/v1/wards
         */
        @GET("api/v1/wards")
        Call<ResponseData<PageResponse<List<WardResponse>>>> getWards(
                        @Query("provinceId") Integer provinceId,
                        @Query("pageNo") int pageNo,
                        @Query("pageSize") int pageSize);

        // ==================== GOONG / PLACES APIs ====================

        /**
         * Get address autocomplete suggestions from Goong
         * Endpoint: GET /api/places/autocomplete
         */
        @GET("api/places/autocomplete")
        Call<List<AddressSuggestion>> getAddressSuggestions(
                        @Query("input") String input,
                        @Query("limit") Integer limit);

        // ==================== COUNTRY APIs ====================

        /**
         * Get all countries with dial codes
         * Endpoint: GET /api/countries
         */
        @GET("api/countries")
        Call<ApiResponse<List<com.hotello.androidclient.dto.country.CountryResponse>>> getAllCountries();

        /**
         * Calculate booking price
         * Endpoint: POST /api/booking/calculate-price
         */
        @POST("api/booking/calculate-price")
        Call<ApiResponse<PriceCalculationResponse>> calculatePrice(@Body PriceCalculationRequest request);

        // ==================== PAYMENT APIs ====================

        /**
         * Get all payment methods
         * Endpoint: GET /api/payment-methods
         */
        @GET("api/payment-methods")
        Call<List<com.hotello.androidclient.dto.payment.PaymentMethodResponse>> getPaymentMethods();

        // ==================== BOOKING APIs ====================

        /**
         * Create a new booking
         * Endpoint: POST /api/booking
         */
        @POST("api/booking")
        Call<ApiResponse<com.hotello.androidclient.dto.booking.BookingResponse>> createBooking(
                        @Body com.hotello.androidclient.dto.booking.BookingRequest request);

        /**
         * Get bookings for a user
         * Endpoint: GET /api/booking
         */
        @GET("api/booking")
        Call<ApiResponse<List<com.hotello.androidclient.dto.booking.BookingResponse>>> getUserBookings(
                        @Query("userID") Integer userId);

        // ==================== VIETQR APIs ====================

        /**
         * Generate VietQR payment code
         * Endpoint: POST /api/vietqr/generate
         */
        @POST("api/vietqr/generate")
        Call<ApiResponse<com.hotello.androidclient.dto.payment.VietQRResponse>> generateVietQR(
                        @Body com.hotello.androidclient.dto.payment.VietQRRequest request);

        /**
         * Create a new review
         * Endpoint: POST /api/reviews
         */
        @POST("api/reviews")
        Call<com.hotello.androidclient.dto.review.ReviewResponse> createReview(
                        @retrofit2.http.Header("User-Id") Integer userId,
                        @Body com.hotello.androidclient.dto.review.ReviewRequest request);
}
