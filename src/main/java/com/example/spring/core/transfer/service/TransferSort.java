package com.example.spring.core.transfer.service;

import com.example.spring.core.shared.exception.BadRequestException;
import org.springframework.data.domain.Sort;

import java.util.List;

public final class TransferSort {

    private static final List<String> ALLOWED = List.of("id", "amount", "status", "createdAt");

    private TransferSort() {
    }

    public static void validate(Sort sort) {
        for (Sort.Order order : sort) {
            if (!ALLOWED.contains(order.getProperty())) {
                throw BadRequestException.invalidSort(String.join(", ", ALLOWED));
            }
        }
    }
}