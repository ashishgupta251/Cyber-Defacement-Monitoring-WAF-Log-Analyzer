package com.ashish.defacementmonitor.repository;

import com.ashish.defacementmonitor.entity.AttackLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AttackLogRepository extends JpaRepository<AttackLog, Long> {
}
