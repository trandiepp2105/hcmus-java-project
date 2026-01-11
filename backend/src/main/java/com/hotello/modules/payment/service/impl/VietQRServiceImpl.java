package com.hotello.modules.payment.service.impl;

import com.hotello.modules.payment.config.VietQRConfig;
import com.hotello.modules.payment.dto.request.VietQRRequest;
import com.hotello.modules.payment.dto.response.VietQRResponse;
import com.hotello.modules.payment.service.VietQRService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Implementation của VietQRService
 * Tạo mã QR thanh toán theo chuẩn VietQR (NAPAS)
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class VietQRServiceImpl implements VietQRService {

    private final VietQRConfig vietQRConfig;

    // Mapping mã ngân hàng -> tên ngân hàng
    private static final Map<String, String> BANK_NAMES = new HashMap<>();

    static {
        BANK_NAMES.put("VBA", "Agribank");
        BANK_NAMES.put("VCB", "Vietcombank");
        BANK_NAMES.put("ICB", "VietinBank");
        BANK_NAMES.put("BIDV", "BIDV");
        BANK_NAMES.put("TCB", "Techcombank");
        BANK_NAMES.put("MB", "MB Bank");
        BANK_NAMES.put("TPB", "TPBank");
        BANK_NAMES.put("ACB", "ACB");
        BANK_NAMES.put("VPB", "VPBank");
        BANK_NAMES.put("STB", "Sacombank");
    }

    @Override
    public VietQRResponse generateQR(VietQRRequest request) {
        // Tạo nội dung thanh toán
        String description = buildDescription(request);

        // Tạo URL QR
        String qrUrl = buildQRUrl(request.getAmount(), description);

        log.info("Generated VietQR for order {}: amount={}, url={}",
                request.getOrderId(), request.getAmount(), qrUrl);

        return VietQRResponse.builder()
                .qrUrl(qrUrl)
                .bankId(vietQRConfig.getBankId())
                .bankName(BANK_NAMES.getOrDefault(vietQRConfig.getBankId(), vietQRConfig.getBankId()))
                .accountNo(vietQRConfig.getAccountNo())
                .accountName(vietQRConfig.getAccountName())
                .amount(request.getAmount())
                .description(description)
                .build();
    }

    @Override
    public String generateQRUrl(Long amount, String orderId) {
        String description = "Thanh toan don hang " + orderId;
        return buildQRUrl(amount, description);
    }

    /**
     * Xây dựng nội dung thanh toán từ request
     */
    private String buildDescription(VietQRRequest request) {
        if (request.getDescription() != null && !request.getDescription().isBlank()) {
            return request.getDescription() + " " + request.getOrderId();
        }
        return "Thanh toan Hotello " + request.getOrderId();
    }

    /**
     * Xây dựng URL hình ảnh QR từ VietQR API
     * Format:
     * https://img.vietqr.io/image/{BANK_ID}-{ACCOUNT_NO}-{TEMPLATE}.png?amount={AMOUNT}&addInfo={DESCRIPTION}
     */
    private String buildQRUrl(Long amount, String description) {
        String encodedDescription = URLEncoder.encode(description, StandardCharsets.UTF_8);

        return String.format("%s/%s-%s-%s.png?amount=%d&addInfo=%s",
                vietQRConfig.getBaseUrl(),
                vietQRConfig.getBankId(),
                vietQRConfig.getAccountNo(),
                vietQRConfig.getTemplate(),
                amount,
                encodedDescription);
    }
}
