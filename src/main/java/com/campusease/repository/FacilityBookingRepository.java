package com.campusease.repository;

import com.campusease.model.Facility;
import com.campusease.model.FacilityBooking;
import com.campusease.model.Status;
import com.campusease.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.campusease.model.CampusRequest;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface FacilityBookingRepository extends JpaRepository<FacilityBooking, Long> {

    List<FacilityBooking> findByFacilityOrderByStartTimeAsc(Facility facility);

    List<FacilityBooking> findByBookedByOrderByStartTimeDesc(User bookedBy);

    List<FacilityBooking> findByStatusOrderByStartTimeDesc(Status status);

    Optional<FacilityBooking> findByRequestId(Long requestId);

    Optional<FacilityBooking> findByRequest(CampusRequest request);

    @Query("SELECT b FROM FacilityBooking b WHERE b.facility.id = :facilityId AND b.status != com.campusease.model.Status.REJECTED " +
           "AND ((b.startTime < :endTime AND b.endTime > :startTime))")
    List<FacilityBooking> findOverlappingBookings(@Param("facilityId") Long facilityId,
                                                  @Param("startTime") LocalDateTime startTime,
                                                  @Param("endTime") LocalDateTime endTime);

    @Query("SELECT COUNT(b) FROM FacilityBooking b WHERE b.status = com.campusease.model.Status.APPROVED")
    long countApprovedBookings();
}
