package com.ashish.defacementmonitor.repository;

import com.ashish.defacementmonitor.entity.DefacementAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DefacementAlertRepository extends JpaRepository<DefacementAlert, Long> {
    List<DefacementAlert> findByWebsiteIdIn(List<Long> websiteIds);
}
