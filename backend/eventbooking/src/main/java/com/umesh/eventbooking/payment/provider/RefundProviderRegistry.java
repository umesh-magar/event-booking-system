package com.umesh.eventbooking.payment.provider;

import com.umesh.eventbooking.common.exception.InvalidPaymentException;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
@Component
public class RefundProviderRegistry {
    private final Map<String, PaymentRefundProvider> providers;
    public RefundProviderRegistry(List<PaymentRefundProvider> providerList){
        this.providers=providerList
                .stream()
                .collect(Collectors.toMap(
                        provider->provider.getProviderName()
                                .toUpperCase(Locale.ROOT),
                Function.identity()));
    }
    public  PaymentRefundProvider getProvider(String name){
        PaymentRefundProvider provider=providers.get(name.toUpperCase(Locale.ROOT));
        if(provider==null){
            throw new InvalidPaymentException("Refund provider not supported: " + name);
        }
        return provider;
    }

}
