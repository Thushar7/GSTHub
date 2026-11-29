package com.example.GSTHub.Repository;
import com.example.GSTHub.Model.AccountingEntry;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
public interface AccountingEntryRepository extends JpaRepository<AccountingEntry, Long> {
    @EntityGraph(attributePaths = "client")
    @org.springframework.data.jpa.repository.Query("select a from AccountingEntry a where (:clientId is null or a.client.id=:clientId) and (:startDate is null or a.transactionDate>=:startDate) and (:endDate is null or a.transactionDate<=:endDate) and (:type is null or upper(a.transactionType)=upper(:type))")
    Page<AccountingEntry> filter(@org.springframework.data.repository.query.Param("clientId") Long clientId,@org.springframework.data.repository.query.Param("startDate") LocalDate startDate,@org.springframework.data.repository.query.Param("endDate") LocalDate endDate,@org.springframework.data.repository.query.Param("type") String type,Pageable pageable);
    @EntityGraph(attributePaths = "client") Page<AccountingEntry> findByClientId(Long clientId, Pageable pageable);
    @EntityGraph(attributePaths = "client") Page<AccountingEntry> findByTransactionDateBetween(LocalDate from, LocalDate to, Pageable pageable);
    @EntityGraph(attributePaths = "client") Page<AccountingEntry> findByTransactionType(String type, Pageable pageable);
    @EntityGraph(attributePaths = "client") Page<AccountingEntry> findByClientIdAndTransactionDateBetweenAndTransactionType(Long clientId, LocalDate from, LocalDate to, String type, Pageable pageable);
}
