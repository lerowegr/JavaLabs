package ru.fa.finance.web.repository.jpa;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TransactionJpaRepository extends JpaRepository<TransactionEntity, UUID> {
    @Modifying
    @Query("delete from TransactionEntity t where t.id = :id")
    int removeById(@Param("id") UUID id);
}
