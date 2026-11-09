package com.campusease.repository;

import com.campusease.model.Facility;
import com.campusease.model.FacilityCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FacilityRepository extends JpaRepository<Facility, Long> {
    List<Facility> findByCategory(FacilityCategory category);
    List<Facility> findByIsAvailableTrue();
}
