package com.umesh.eventbooking.payment.provider;

import com.umesh.eventbooking.common.exception.InvalidBookingException;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
@Component
public class PaymentProviderRegistry {
    private final Map<String,PaymentProvider> providers;
    public PaymentProviderRegistry(List<PaymentProvider>providerList){
        this.providers=providerList.stream().collect(Collectors.toMap(
                provider-> provider.getProviderName()
                                .toUpperCase(Locale.ROOT),
                Function.identity()
        ));
    }
    public PaymentProvider getProvider(String providerName){
        PaymentProvider provider= providers.get(
                providerName.toUpperCase(Locale.ROOT)
        );
        if(provider==null){
            throw new InvalidBookingException("Unsupported payment provider :" + providerName);
        }
        return provider;
    }
}
