package com.sabih.minipay.service;

import com.sabih.minipay.domain.Payment;
import com.sabih.minipay.repository.LedgerEntryRepository;
import org.springframework.stereotype.Service;

@Service
public class LedgerService {

    /** Account names used in the ledger. Keep them as constants so typos fail at compile time. */
    public static final String CUSTOMER_FUNDS = "CUSTOMER_FUNDS";
    public static final String MERCHANT_BALANCE = "MERCHANT_BALANCE";

    private final LedgerEntryRepository entries;

    public LedgerService(LedgerEntryRepository entries) {
        this.entries = entries;
    }

    /**
     * TODO (Day 4): when a payment is PAID write two entries of the same amount:
     * DEBIT CUSTOMER_FUNDS and CREDIT MERCHANT_BALANCE.
     */
    public void recordPayment(Payment payment) {
        throw new UnsupportedOperationException("TODO Day 4: implement LedgerService.recordPayment");
    }

    /** TODO (Day 4): the mirror image of recordPayment (swap DEBIT and CREDIT). */
    public void recordRefund(Payment payment) {
        throw new UnsupportedOperationException("TODO Day 4: implement LedgerService.recordRefund");
    }
}
