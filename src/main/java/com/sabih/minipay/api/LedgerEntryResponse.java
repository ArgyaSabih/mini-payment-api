package com.sabih.minipay.api;

import com.sabih.minipay.domain.LedgerEntry;

import java.time.Instant;

public record LedgerEntryResponse(String account, String direction, long amount, Instant createdAt) {

    public static LedgerEntryResponse from(LedgerEntry e) {
        return new LedgerEntryResponse(e.getAccount(), e.getDirection().name(), e.getAmount(), e.getCreatedAt());
    }
}
