package com.psi.Bijuli_Workspace.repository;

import com.psi.Bijuli_Workspace.model.IrdPurchaseReturnRegisterEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IrdPurchaseReturnRegisterRepository extends JpaRepository<IrdPurchaseReturnRegisterEntry, Long> {
    @Query("""
            select e from IrdPurchaseReturnRegisterEntry e
            where (:bsYear is null or e.bsYear = :bsYear)
              and (:bsMonth is null or e.bsMonth = :bsMonth)
            order by e.date desc, e.id desc
            """)
    List<IrdPurchaseReturnRegisterEntry> search(@Param("bsYear") Integer bsYear,
            @Param("bsMonth") Integer bsMonth);
}
