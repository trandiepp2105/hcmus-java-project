package com.hotello.modules.payment.service;

import com.hotello.modules.payment.model.PaymentMethod;
import java.util.List;

public interface PaymentMethodService {
    List<PaymentMethod> getAllPaymentMethods();
}
