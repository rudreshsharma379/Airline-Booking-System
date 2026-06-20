package com.airline.booking.repository;

import com.airline.booking.model.PassengerProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PassengerProfileRepository extends JpaRepository<PassengerProfile, Long> {
    List<PassengerProfile> findByUserId(Long userId);

    @org.springframework.data.jpa.repository.Query("SELECT new com.airline.booking.dto.DemographicReportDto(p.gender, COUNT(p)) FROM PassengerProfile p GROUP BY p.gender ORDER BY COUNT(p) DESC")
    List<com.airline.booking.dto.DemographicReportDto> getDemographicsByGender();

    @org.springframework.data.jpa.repository.Query("SELECT new com.airline.booking.dto.PreferenceReportDto('Meal', p.mealPreference, COUNT(p)) FROM PassengerProfile p WHERE p.mealPreference IS NOT NULL GROUP BY p.mealPreference ORDER BY COUNT(p) DESC")
    List<com.airline.booking.dto.PreferenceReportDto> getMealPreferences();

    @org.springframework.data.jpa.repository.Query("SELECT new com.airline.booking.dto.PreferenceReportDto('Seat', p.seatPreference, COUNT(p)) FROM PassengerProfile p WHERE p.seatPreference IS NOT NULL GROUP BY p.seatPreference ORDER BY COUNT(p) DESC")
    List<com.airline.booking.dto.PreferenceReportDto> getSeatPreferences();
}
