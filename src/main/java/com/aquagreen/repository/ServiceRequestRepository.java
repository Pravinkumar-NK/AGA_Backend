package com.aquagreen.repository;
import com.aquagreen.model.ServiceRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
@Repository
public interface ServiceRequestRepository extends JpaRepository<ServiceRequest,Long> {
    // Paginated — use these in list endpoints
    Page<ServiceRequest> findAllByOrderByCreatedAtDesc(Pageable pageable);
    Page<ServiceRequest> findByStatusOrderByCreatedAtDesc(String status, Pageable pageable);
    Page<ServiceRequest> findByAssignedTechnicianOrderByCreatedAtDesc(String technician, Pageable pageable);
    Page<ServiceRequest> findByStatusAndAssignedTechnicianOrderByCreatedAtDesc(String status, String technician, Pageable pageable);
    // Unpaginated — kept for billing/reports
    List<ServiceRequest> findAllByOrderByCreatedAtDesc();
    long countByStatus(String status);

    // Alert queries — find service requests with upcoming filter/service due dates
    @org.springframework.data.jpa.repository.Query(
        "SELECT s FROM ServiceRequest s WHERE s.status='COMPLETED' AND s.nextFilterDueDate IS NOT NULL AND s.nextFilterDueDate BETWEEN :from AND :to ORDER BY s.nextFilterDueDate ASC")
    List<ServiceRequest> findFiltersDueBetween(
        @org.springframework.data.repository.query.Param("from") java.time.LocalDateTime from,
        @org.springframework.data.repository.query.Param("to")   java.time.LocalDateTime to);

    @org.springframework.data.jpa.repository.Query(
        "SELECT s FROM ServiceRequest s WHERE s.status='COMPLETED' AND s.nextServiceDueDate IS NOT NULL AND s.nextServiceDueDate BETWEEN :from AND :to ORDER BY s.nextServiceDueDate ASC")
    List<ServiceRequest> findServicesDueBetween(
        @org.springframework.data.repository.query.Param("from") java.time.LocalDateTime from,
        @org.springframework.data.repository.query.Param("to")   java.time.LocalDateTime to);

    // Customer 360 history — match by mobile since not every ServiceRequest is linked via customer_id
    List<ServiceRequest> findByCustomerMobileOrderByCreatedAtDesc(String customerMobile);

    // Part-replacement / maintenance-reminder feature — scans completed services
    // with logged spare parts to work out per-customer "last replaced" dates.
    List<ServiceRequest> findByStatusAndSparePartsJsonIsNotNullOrderByCompletedAtDesc(String status);

    /**
     * Lightweight version of the above for the Maintenance feature — selects
     * only the columns actually needed instead of full entities. The plain
     * entity version above forces Hibernate to resolve the EAGER `customer`
     * association on every single row (N+1), which was fine at small data
     * volumes but times out once there are 1000+ completed tickets.
     * Columns, in order: id, customerId, customerName, customerMobile,
     * customerAddress, productName, completedAt, sparePartsJson, ticketNumber.
     */
    @org.springframework.data.jpa.repository.Query(
        "SELECT sr.id, sr.customer.id, sr.customerName, sr.customerMobile, sr.customerAddress, " +
        "sr.productName, sr.completedAt, sr.sparePartsJson, sr.ticketNumber " +
        "FROM ServiceRequest sr WHERE sr.status = 'COMPLETED' AND sr.sparePartsJson IS NOT NULL")
    List<Object[]> findCompletedWithPartsLite();

    @org.springframework.data.jpa.repository.Query("SELECT s.serviceCode FROM ServiceRequest s WHERE s.serviceCode IS NOT NULL")
    List<String> findAllServiceCodes();
    @org.springframework.data.jpa.repository.Query("SELECT s.ticketNumber FROM ServiceRequest s WHERE s.ticketNumber IS NOT NULL")
    List<String> findAllTicketNumbers();
    List<ServiceRequest> findByServiceCodeIsNullOrderByIdAsc();
    // Idempotency check for bulk imports — lets the same import be safely re-run
    boolean existsByCustomerMobileAndCompletedAtAndTotalBillAmount(String customerMobile, java.time.LocalDateTime completedAt, java.math.BigDecimal totalBillAmount);

    /**
     * Lightweight projection for the Maintenance feature — selects only the
     * columns it actually needs, WITHOUT loading full ServiceRequest
     * entities (which would trigger the EAGER `customer` join once PER ROW
     * via Hibernate's entity loading — this is what caused this endpoint to
     * time out once the table grew past a few hundred rows). A single JOIN
     * inside one query, as below, is fine — it's still just one round trip.
     * Columns: [0]=customerMobile [1]=customerName [2]=customerAddress
     *          [3]=productName [4]=sparePartsJson [5]=completedAt
     *          [6]=ticketNumber [7]=customerId
     */
    @org.springframework.data.jpa.repository.Query(
        "SELECT sr.customerMobile, sr.customerName, sr.customerAddress, sr.productName, " +
        "sr.sparePartsJson, sr.completedAt, sr.ticketNumber, sr.customer.id " +
        "FROM ServiceRequest sr WHERE sr.status = 'COMPLETED' AND sr.sparePartsJson IS NOT NULL " +
        "ORDER BY sr.completedAt DESC")
    List<Object[]> findCompletedWithPartsProjection();

    // Lightweight projection for bar-chart bucketing — [0]=completedAt [1]=totalBillAmount
    @org.springframework.data.jpa.repository.Query(
        "SELECT sr.completedAt, sr.totalBillAmount FROM ServiceRequest sr WHERE sr.completedAt >= :since")
    List<Object[]> findAmountsSince(@org.springframework.data.repository.query.Param("since") java.time.LocalDateTime since);

    @org.springframework.data.jpa.repository.Query("SELECT COALESCE(SUM(sr.totalBillAmount),0) FROM ServiceRequest sr WHERE sr.completedAt BETWEEN :from AND :to")
    java.math.BigDecimal sumRevenueBetween(@org.springframework.data.repository.query.Param("from") java.time.LocalDateTime from,
                                            @org.springframework.data.repository.query.Param("to")   java.time.LocalDateTime to);
    @org.springframework.data.jpa.repository.Query("SELECT COUNT(sr) FROM ServiceRequest sr WHERE sr.completedAt BETWEEN :from AND :to")
    long countBetween(@org.springframework.data.repository.query.Param("from") java.time.LocalDateTime from,
                       @org.springframework.data.repository.query.Param("to")   java.time.LocalDateTime to);
}
