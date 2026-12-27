package com.example.spring.core.transfer.repository;

import com.example.spring.core.transfer.entity.Status;
import com.example.spring.core.transfer.entity.Transfer;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import com.example.spring.core.transfer.dto.TransferStatisticsResponse;
import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

public interface TransferRepository extends JpaRepository<Transfer, Long> , JpaSpecificationExecutor<Transfer> {


     static Specification<Transfer> byAccountId(Long accountId) {
        return (root, query, cb) -> {
            if (accountId == null) {
                return null;
            }
            return cb.or(
                    cb.equal(root.get("fromAccountId"), accountId),
                    cb.equal(root.get("toAccountId"), accountId)
            );
        };
    }

    static Specification<Transfer> hasStatus(Status status) {
        return (root, query, cb) ->
                status == null ? null : cb.equal(root.get("status"), status);
    }

   static Specification<Transfer> amountGreaterThanOrEqual(BigDecimal minAmount) {
        return (root, query, cb) ->
                minAmount == null ? null : cb.greaterThanOrEqualTo(root.get("amount"), minAmount);
    }



    long countByStatus(Status status);
    Optional<Transfer> findByUserIdAndIdempotencyKey(Long userId, UUID idempotencyKey);



    @Query("""
        select new com.example.spring.core.transfer.dto.TransferStatisticsResponse(
            count(t),
            count(case when t.status = com.example.spring.core.transfer.entity.Status.SUCCESSFUL then 1 end),
            count(case when t.status = com.example.spring.core.transfer.entity.Status.PENDING then 1 end),
            sum(case when t.status = com.example.spring.core.transfer.entity.Status.SUCCESSFUL then t.amount end)
        )
        from Transfer t
        """)
    TransferStatisticsResponse getStatistics();

}
