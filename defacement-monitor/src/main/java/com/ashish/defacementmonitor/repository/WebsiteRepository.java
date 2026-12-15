package com.ashish.defacementmonitor.repository;

import com.ashish.defacementmonitor.entity.User;
import com.ashish.defacementmonitor.entity.Website;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WebsiteRepository extends JpaRepository<Website, Long> {
    List<Website> findByOwner(User owner);
}
