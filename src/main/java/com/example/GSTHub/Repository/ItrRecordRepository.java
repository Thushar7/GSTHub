package com.example.GSTHub.Repository;
import com.example.GSTHub.Model.ItrRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ItrRecordRepository extends JpaRepository<ItrRecord, Long> {
    @EntityGraph(attributePaths = "client")
    @org.springframework.data.jpa.repository.Query("select r from ItrRecord r where (:clientId is null or r.client.id=:clientId) and (:year is null or r.financialYear=:year) and (:status is null or upper(r.status)=upper(:status))")
    Page<ItrRecord> filter(@org.springframework.data.repository.query.Param("clientId") Long clientId,@org.springframework.data.repository.query.Param("year") String year,@org.springframework.data.repository.query.Param("status") String status,Pageable pageable);
    @EntityGraph(attributePaths = "client") Page<ItrRecord> findByClientId(Long clientId, Pageable pageable);
    @EntityGraph(attributePaths = "client") Page<ItrRecord> findByFinancialYear(String financialYear, Pageable pageable);
    @EntityGraph(attributePaths = "client") Page<ItrRecord> findByStatus(String status, Pageable pageable);
    @EntityGraph(attributePaths = "client") Page<ItrRecord> findByClientIdAndFinancialYearAndStatus(Long clientId, String financialYear, String status, Pageable pageable);
    boolean existsByClientIdAndFinancialYearAndReturnType(Long clientId, String year, String type);
}
