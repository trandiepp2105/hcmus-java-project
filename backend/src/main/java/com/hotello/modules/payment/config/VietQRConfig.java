package com.hotello.modules.payment.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration cho VietQR - tạo mã QR thanh toán
 * Sử dụng chuẩn VietQR của NAPAS
 */
@Configuration
@ConfigurationProperties(prefix = "vietqr")
@Getter
@Setter
public class VietQRConfig {

    /**
     * Mã ngân hàng (VBA = Agribank, VCB = Vietcombank, ICB = VietinBank, ...)
     */
    private String bankId = "VBA";

    /**
     * Số tài khoản nhận tiền
     */
    private String accountNo;

    /**
     * Tên chủ tài khoản (hiển thị khi quét QR)
     */
    private String accountName = "HOTELLO";

    /**
     * URL base của VietQR API
     */
    private String baseUrl = "https://img.vietqr.io/image";

    /**
     * Template QR: compact, compact2, qr_only
     */
    private String template = "compact2";
}
