package com.aquagreen.repository;
import com.aquagreen.model.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
@Repository
public interface CustomerRepository extends JpaRepository<Customer,Long> {
    Page<Customer> findByActiveTrueOrderByCreatedAtDesc(Pageable pageable);
    List<Customer> findByActiveTrueOrderByCreatedAtDesc();
    List<Customer> findAllByOrderByCreatedAtDesc();
    List<Customer> findByNameContainingIgnoreCaseOrMobileContaining(String name, String mobile);
    Page<Customer> findByNameContainingIgnoreCaseOrMobileContaining(String name, String mobile, Pageable pageable);
    // Matches on any related character(s) in name, mobile, email, or customer code —
    // substring, case-insensitive, so partial/typo-tolerant search works while typing.
    Page<Customer> findByNameContainingIgnoreCaseOrMobileContainingOrEmailContainingIgnoreCaseOrCustomerCodeContainingIgnoreCase(
            String name, String mobile, String email, String customerCode, Pageable pageable);
    java.util.Optional<Customer> findByMobile(String mobile);
    long countByActiveTrue();
    @org.springframework.data.jpa.repository.Query("SELECT c.customerCode FROM Customer c WHERE c.customerCode IS NOT NULL")
    List<String> findAllCustomerCodes();
    List<Customer> findByCustomerCodeIsNullOrderByIdAsc();
}
