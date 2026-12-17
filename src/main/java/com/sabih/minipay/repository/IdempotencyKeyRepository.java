package com.sabih.minipay.repository;

import com.sabih.minipay.domain.IdempotencyKeyRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface IdempotencyKeyRepository extends JpaRepository<IdempotencyKeyRecord, Long> {

    Optional<IdempotencyKeyRecord> findByMerchantIdAndKeyValue(String merchantId, String keyValue);
}
