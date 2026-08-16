package com.bank.credit.service;

import com.bank.credit.dto.CreditCardRequest;
import com.bank.credit.dto.CreditRequest;
import com.bank.credit.dto.CustomerDto;
import com.bank.credit.exception.BusinessException;
import com.bank.credit.model.CreditCardType;
import com.bank.credit.model.CreditType;
import com.bank.credit.repository.CreditRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

/**
 * Validates credit product eligibility based on customer type and business rules.
 */
@Component
@RequiredArgsConstructor
public class CreditEligibilityValidator {

    private static final String PERSONAL = "PERSONAL";
    private static final String BUSINESS = "BUSINESS";

    private final CreditRepository creditRepository;

    public Mono<Void> validateCreditCreation(CustomerDto customer, CreditRequest request) {
        return validateCustomerTypeAlignment(customer.getCustomerType(), request.getCreditType().name())
                .then(validatePersonalCreditLimit(customer, request.getCreditType()));
    }

    public Mono<Void> validateCreditCardCreation(CustomerDto customer, CreditCardRequest request) {
        return validateCustomerTypeAlignment(customer.getCustomerType(), request.getCardType().name());
    }

    public Mono<Void> validateCreditUpdate(CustomerDto customer, CreditRequest request) {
        return validateCustomerTypeAlignment(customer.getCustomerType(), request.getCreditType().name());
    }

    private Mono<Void> validateCustomerTypeAlignment(String customerType, String productType) {
        if (PERSONAL.equalsIgnoreCase(customerType) && !PERSONAL.equalsIgnoreCase(productType)) {
            return Mono.error(new BusinessException(
                    "Personal customers can only open PERSONAL credit products",
                    HttpStatus.BAD_REQUEST));
        }
        if (BUSINESS.equalsIgnoreCase(customerType) && !BUSINESS.equalsIgnoreCase(productType)) {
            return Mono.error(new BusinessException(
                    "Business customers can only open BUSINESS credit products",
                    HttpStatus.BAD_REQUEST));
        }
        return Mono.empty();
    }

    private Mono<Void> validatePersonalCreditLimit(CustomerDto customer, CreditType creditType) {
        if (!PERSONAL.equalsIgnoreCase(customer.getCustomerType()) || creditType != CreditType.PERSONAL) {
            return Mono.empty();
        }
        return creditRepository.countByCustomerIdAndCreditType(customer.getId(), CreditType.PERSONAL)
                .flatMap(count -> {
                    if (count >= 1) {
                        return Mono.error(new BusinessException(
                                "Personal customer already has a personal credit",
                                HttpStatus.CONFLICT));
                    }
                    return Mono.empty();
                });
    }
}
