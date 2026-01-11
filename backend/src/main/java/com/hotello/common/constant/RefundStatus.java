package com.hotello.common.constant;

/**
 * Enum for refund status
 * Represents the current state of a refund request
 */
public enum RefundStatus {
    /**
     * Refund has been requested but not yet processed
     */
    PENDING,

    /**
     * Refund has been successfully processed and money returned
     */
    PROCESSED,

    /**
     * Refund processing failed
     */
    FAILED
}
