package com.hotello.modules.payment.service.impl;

import com.hotello.modules.payment.model.PaymentMethod;
import com.hotello.modules.payment.repository.PaymentMethodRepository;
import com.hotello.modules.payment.service.PaymentMethodService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentMethodServiceImpl implements PaymentMethodService {

    private final PaymentMethodRepository paymentMethodRepository;

    @Override
    public List<PaymentMethod> getAllPaymentMethods() {
        return paymentMethodRepository.findAll();
    }
}
