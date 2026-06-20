package com.airline.booking.repository;

import com.airline.booking.model.OtpEntity;
import com.airline.booking.model.OtpType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OtpRepository extends JpaRepository<OtpEntity, Long> {
    Optional<OtpEntity> findByUserIdAndType(Long userId, OtpType type);
}
