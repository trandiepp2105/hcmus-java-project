package com.hotello.modules.partner.dto.request;

import com.hotello.modules.partner.util.ReviewCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * Request DTO for creating a new review
 */
@Data
@Schema(description = "Request DTO for creating a hotel review")
public class ReviewRequest {

    @NotNull(message = "Booking ID is required")
    @Schema(description = "ID của booking đã hoàn thành", example = "123")
    private Integer bookingId;

    @NotNull(message = "Partner ID is required")
    @Schema(description = "ID của khách sạn được đánh giá", example = "45")
    private Integer partnerId;

    @NotNull(message = "Overall rating is required")
    @Min(value = 1, message = "Rating must be at least 1")
    @Max(value = 5, message = "Rating must be at most 5")
    @Schema(description = "Điểm tổng thể (1-5 sao)", example = "4")
    private Integer overallRating;

    @Size(min = 30, message = "Comment must be at least 30 characters")
    @Size(max = 5000, message = "Comment must not exceed 5000 characters")
    @Schema(description = "Nội dung đánh giá (tối thiểu 30 ký tự)", example = "Khách sạn rất đẹp, nhân viên thân thiện...")
    private String comment;

    @Schema(description = "Ẩn tên người đánh giá", example = "false")
    private Boolean isAnonymous = false;

    @NotEmpty(message = "Category ratings are required")
    @Schema(description = "Điểm theo từng khía cạnh")
    private List<CategoryRatingRequest> categoryRatings;

    @Schema(description = "Danh sách URL media (ảnh/video)")
    @Size(max = 10, message = "Maximum 10 media items allowed")
    private List<MediaRequest> mediaList;

    /**
     * Inner class for category rating
     */
    @Data
    public static class CategoryRatingRequest {
        @NotNull(message = "Category is required")
        @Schema(description = "Loại đánh giá", example = "LOCATION")
        private ReviewCategory category;

        @NotNull(message = "Rating is required")
        @Min(value = 1, message = "Rating must be at least 1")
        @Max(value = 5, message = "Rating must be at most 5")
        @Schema(description = "Điểm (1-5)", example = "4")
        private Integer rating;
    }

    /**
     * Inner class for media upload
     */
    @Data
    public static class MediaRequest {
        @NotBlank(message = "Media URL is required")
        @Schema(description = "URL của ảnh/video", example = "https://example.com/image.jpg")
        private String mediaUrl;

        @Schema(description = "Loại media", example = "IMAGE")
        private String mediaType = "IMAGE";
    }
}
