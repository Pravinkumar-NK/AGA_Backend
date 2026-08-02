package com.aquagreen.repository;
import com.aquagreen.model.Sale;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.util.List;
@Repository
public interface SaleRepository extends JpaRepository<Sale,Long> {
    Page<Sale> findAllByOrderByCreatedAtDesc(Pageable pageable);
    List<Sale> findAllByOrderByCreatedAtDesc();
    @Query("SELECT COALESCE(SUM(s.totalAmount),0) FROM Sale s")
    BigDecimal sumTotalRevenue();
    @Query("SELECT COALESCE(SUM(s.totalAmount),0) FROM Sale s WHERE MONTH(s.createdAt)=MONTH(CURRENT_DATE) AND YEAR(s.createdAt)=YEAR(CURRENT_DATE)")
    BigDecimal sumMonthlyRevenue();
    @Query("SELECT COALESCE(SUM(s.totalAmount),0) FROM Sale s WHERE s.createdAt BETWEEN :from AND :to")
    BigDecimal sumRevenueBetween(@org.springframework.data.repository.query.Param("from") java.time.LocalDateTime from,
                                  @org.springframework.data.repository.query.Param("to")   java.time.LocalDateTime to);
    @Query("SELECT COUNT(s) FROM Sale s WHERE s.createdAt BETWEEN :from AND :to")
    long countBetween(@org.springframework.data.repository.query.Param("from") java.time.LocalDateTime from,
                       @org.springframework.data.repository.query.Param("to")   java.time.LocalDateTime to);
    // For dashboard monthly chart — group sales by month
    @Query("SELECT MONTH(s.createdAt) as month, COALESCE(SUM(s.totalAmount),0) as total FROM Sale s WHERE YEAR(s.createdAt)=YEAR(CURRENT_DATE) GROUP BY MONTH(s.createdAt) ORDER BY MONTH(s.createdAt)")
    List<Object[]> monthlySaleTotals();
    long count();
    // Customer 360 history
    List<Sale> findByCustomerMobileOrderByCreatedAtDesc(String customerMobile);
    @Query("SELECT s.saleCode FROM Sale s WHERE s.saleCode IS NOT NULL")
    List<String> findAllSaleCodes();
    @Query("SELECT s.invoiceNumber FROM Sale s WHERE s.invoiceNumber IS NOT NULL")
    List<String> findAllInvoiceNumbers();
    @Query("SELECT DISTINCT s.productName FROM Sale s WHERE s.productName IS NOT NULL AND s.productName <> ''")
    List<String> findDistinctProductNames();
    List<Sale> findBySaleCodeIsNullOrderByIdAsc();
    // Idempotency check for bulk imports — lets the same import be safely re-run
    boolean existsByCustomerMobileAndCreatedAtAndTotalAmount(String customerMobile, java.time.LocalDateTime createdAt, BigDecimal totalAmount);
    // Lightweight projection for bar-chart bucketing — [0]=createdAt [1]=totalAmount
    @Query("SELECT s.createdAt, s.totalAmount FROM Sale s WHERE s.createdAt >= :since")
    List<Object[]> findAmountsSince(@org.springframework.data.repository.query.Param("since") java.time.LocalDateTime since);
}
