package com.hotello.modules.partner.dto.response;

import com.hotello.modules.partner.util.ReviewCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Review Response DTO - complete review information
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Response DTO chứa thông tin đánh giá")
public class ReviewResponse {

    @Schema(description = "ID của đánh giá")
    private Integer id;

    @Schema(description = "ID của booking")
    private Integer bookingId;

    @Schema(description = "ID của khách sạn")
    private Integer partnerId;

    @Schema(description = "Tên khách sạn")
    private String partnerName;

    @Schema(description = "ID của người đánh giá")
    private Integer userId;

    @Schema(description = "Tên người đánh giá (có thể là tên viết tắt nếu ẩn danh)")
    private String userName;

    @Schema(description = "Avatar người đánh giá")
    private String userAvatar;

    @Schema(description = "Loại phòng đã đặt")
    private String roomTypeName;

    @Schema(description = "Điểm tổng thể (1-5)")
    private Integer overallRating;

    @Schema(description = "Nội dung đánh giá")
    private String comment;

    @Schema(description = "Có ẩn danh không")
    private Boolean isAnonymous;

    @Schema(description = "Thời gian đánh giá")
    private LocalDateTime createdAt;

    @Schema(description = "Điểm theo từng khía cạnh")
    private List<CategoryRatingResponse> categoryRatings;

    @Schema(description = "Danh sách ảnh/video")
    private List<MediaResponse> media;

    /**
     * Inner class for category rating response
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CategoryRatingResponse {
        @Schema(description = "Loại đánh giá")
        private ReviewCategory category;

        @Schema(description = "Tên tiếng Việt")
        private String categoryNameVi;

        @Schema(description = "Điểm (1-5)")
        private Integer rating;
    }

    /**
     * Inner class for media response
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class MediaResponse {
        @Schema(description = "ID của media")
        private Integer id;

        @Schema(description = "URL của ảnh/video")
        private String mediaUrl;

        @Schema(description = "Loại media (IMAGE/VIDEO)")
        private String mediaType;
    }
}
