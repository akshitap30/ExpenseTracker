package com.project1.ExpenseTracker.repository;

import com.project1.ExpenseTracker.entity.RefreshSession;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface RefreshSessions extends JpaRepository<RefreshSession, String> {
    @Modifying
    @Query("delete from RefreshSession s where s.digest = :digest")
    int consume(@Param("digest") String digest);

    @Modifying
    @Query("delete from RefreshSession s where s.expiresAt <= :now")
    int purgeExpired(@Param("now") java.time.Instant now);
}
