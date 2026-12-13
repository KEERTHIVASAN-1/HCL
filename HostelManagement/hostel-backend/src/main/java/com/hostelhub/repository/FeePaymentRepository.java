package com.hostelhub.repository;

import com.hostelhub.entity.FeePayment;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FeePaymentRepository extends JpaRepository<FeePayment, Long> {

    @Query("select coalesce(sum(payment.amount), 0) from FeePayment payment "
            + "where payment.fee.id = :feeId")
    BigDecimal sumAmountByFeeId(@Param("feeId") Long feeId);

    @EntityGraph(attributePaths = "fee")
    List<FeePayment> findAllByFee_IdOrderByPaidAtDesc(Long feeId);
}
