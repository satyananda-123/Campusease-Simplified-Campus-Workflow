package com.campusease.service;

import com.campusease.model.CampusRequest;
import com.campusease.model.Facility;
import com.campusease.model.FacilityBooking;
import com.campusease.model.FacilityCategory;
import com.campusease.model.Status;
import com.campusease.model.User;
import com.campusease.repository.FacilityBookingRepository;
import com.campusease.repository.FacilityRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class FacilityService {

    private final FacilityRepository facilityRepository;
    private final FacilityBookingRepository bookingRepository;

    public FacilityService(FacilityRepository facilityRepository, FacilityBookingRepository bookingRepository) {
        this.facilityRepository = facilityRepository;
        this.bookingRepository = bookingRepository;
    }

    public List<Facility> getAllFacilities() {
        return facilityRepository.findAll();
    }

    public List<Facility> getFacilitiesByCategory(FacilityCategory category) {
        return facilityRepository.findByCategory(category);
    }

    public Optional<Facility> getFacilityById(Long id) {
        return facilityRepository.findById(id);
    }

    public boolean isFacilityAvailable(Long facilityId, LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null || start.isAfter(end)) return false;
        List<FacilityBooking> overlapping = bookingRepository.findOverlappingBookings(facilityId, start, end);
        return overlapping.isEmpty();
    }

    @Transactional
    public FacilityBooking createBooking(Long facilityId, User user, LocalDateTime start, LocalDateTime end, String purpose) {
        return createBooking(facilityId, null, user, start, end, purpose, Status.APPROVED);
    }

    @Transactional
    public FacilityBooking createBooking(Long facilityId, CampusRequest request, User user, LocalDateTime start, LocalDateTime end, String purpose, Status status) {
        Facility facility = facilityRepository.findById(facilityId)
                .orElseThrow(() -> new IllegalArgumentException("Facility not found"));

        if (!isFacilityAvailable(facilityId, start, end)) {
            throw new IllegalStateException("Facility is already booked for the selected time slot.");
        }

        FacilityBooking booking = new FacilityBooking(
                facility,
                request,
                user,
                start,
                end,
                purpose,
                status != null ? status : Status.APPROVED
        );

        return bookingRepository.save(booking);
    }

    public List<FacilityBooking> getAllBookings() {
        return bookingRepository.findAll();
    }

    public List<FacilityBooking> getUserBookings(User user) {
        return bookingRepository.findByBookedByOrderByStartTimeDesc(user);
    }
}
