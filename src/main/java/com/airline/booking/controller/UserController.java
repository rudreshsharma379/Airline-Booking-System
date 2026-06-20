package com.airline.booking.controller;

import com.airline.booking.dto.BookingDto;
import com.airline.booking.dto.UpdateProfileRequestDto;
import com.airline.booking.dto.UserProfileResponseDto;
import com.airline.booking.dto.CreateDocumentRequestDto;
import com.airline.booking.dto.CreatePassengerProfileRequestDto;
import com.airline.booking.dto.DocumentDto;
import com.airline.booking.dto.PassengerProfileDto;
import com.airline.booking.model.Booking;
import com.airline.booking.model.Document;
import com.airline.booking.model.DocumentType;
import com.airline.booking.model.Passenger;
import com.airline.booking.model.PassengerProfile;
import com.airline.booking.model.User;
import com.airline.booking.repository.BookingRepository;
import com.airline.booking.repository.DocumentRepository;
import com.airline.booking.repository.PassengerProfileRepository;
import com.airline.booking.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;
    private final DocumentRepository documentRepository;
    private final PassengerProfileRepository passengerProfileRepository;

    public UserController(UserRepository userRepository, BookingRepository bookingRepository, DocumentRepository documentRepository, PassengerProfileRepository passengerProfileRepository) {
        this.userRepository = userRepository;
        this.bookingRepository = bookingRepository;
        this.documentRepository = documentRepository;
        this.passengerProfileRepository = passengerProfileRepository;
    }

    @GetMapping("/profile")
    public ResponseEntity<UserProfileResponseDto> getProfile(Authentication authentication) {
        User currentUser = (User) authentication.getPrincipal();

        // The user must be re-fetched from the database to ensure lazy-loaded collections are initialized
        User fullUser = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<BookingDto> bookingDtos = List.of();
        List<DocumentDto> documentDtos = List.of();
        List<PassengerProfileDto> passengerProfileDtos = List.of();

        if (fullUser instanceof Passenger passenger) {
            bookingDtos = passenger.getBookings().stream()
                    .map(BookingDto::new)
                    .collect(Collectors.toList());

            documentDtos = passenger.getDocuments().stream()
                    .map(DocumentDto::new)
                    .collect(Collectors.toList());

            passengerProfileDtos = passenger.getSavedPassengers().stream()
                    .map(PassengerProfileDto::new)
                    .collect(Collectors.toList());
        }

        UserProfileResponseDto response = new UserProfileResponseDto(fullUser, bookingDtos, documentDtos, passengerProfileDtos);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(@AuthenticationPrincipal User currentUser, @RequestBody UpdateProfileRequestDto request) {
        User userToUpdate = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (request.getName() != null && !request.getName().isBlank()) {
            userToUpdate.setName(request.getName());
        }
        
        if (request.getPhone() != null && !request.getPhone().isBlank()) {
            // If the user changes their phone number, they should technically re-verify it.
            if (!userToUpdate.getPhone().equals(request.getPhone())) {
                userToUpdate.setPhone(request.getPhone());
                userToUpdate.setPhoneVerified(false);
            }
        }

        if (request.getDateOfBirth() != null) {
            userToUpdate.setDateOfBirth(request.getDateOfBirth());
        }

        if (userToUpdate instanceof Passenger passenger) {
            if (request.getPassportId() != null) {
                passenger.setPassportId(request.getPassportId());
            }
            if (request.getMealPreference() != null) {
                passenger.setMealPreference(request.getMealPreference());
            }
            if (request.getSeatPreference() != null) {
                passenger.setSeatPreference(request.getSeatPreference());
            }
            if (request.getSpecialAssistance() != null) {
                passenger.setSpecialAssistance(request.getSpecialAssistance());
            }
            if (request.getEmergencyContactName() != null) {
                passenger.setEmergencyContactName(request.getEmergencyContactName());
            }
            if (request.getEmergencyContactPhone() != null) {
                passenger.setEmergencyContactPhone(request.getEmergencyContactPhone());
            }
            if (request.getEmergencyContactRelation() != null) {
                passenger.setEmergencyContactRelation(request.getEmergencyContactRelation());
            }
        }

        if (request.getEmailNotificationsEnabled() != null) {
            userToUpdate.setEmailNotificationsEnabled(request.getEmailNotificationsEnabled());
        }
        if (request.getSmsNotificationsEnabled() != null) {
            userToUpdate.setSmsNotificationsEnabled(request.getSmsNotificationsEnabled());
        }

        User updatedUser = userRepository.save(userToUpdate);
        return ResponseEntity.ok(updatedUser);
    }

    @PutMapping("/profile/deactivate")
    public ResponseEntity<?> deactivateProfile(@AuthenticationPrincipal User currentUser) {
        User userToUpdate = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        userToUpdate.setActive(false);
        userRepository.save(userToUpdate);
        
        return ResponseEntity.ok("Account successfully deactivated.");
    }

    @DeleteMapping("/profile")
    public ResponseEntity<?> deleteProfile(@AuthenticationPrincipal User currentUser) {
        User userToDelete = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        userRepository.delete(userToDelete);
        
        return ResponseEntity.ok("Account successfully deleted.");
    }

    // Document Management Endpoints

    @PreAuthorize("hasRole('ROLE_PASSENGER')")
    @PostMapping("/documents")
    public ResponseEntity<DocumentDto> addDocument(@AuthenticationPrincipal User currentUser, @Valid @RequestBody CreateDocumentRequestDto request) {
        Document document = new Document(
                currentUser,
                request.getDocumentType(),
                request.getDocumentNumber(),
                request.getIssueDate(),
                request.getExpiryDate(),
                request.getIssuingCountry()
        );
        Document savedDocument = documentRepository.save(document);
        return ResponseEntity.ok(new DocumentDto(savedDocument));
    }

    @PreAuthorize("hasRole('ROLE_PASSENGER')")
    @PutMapping("/documents/{documentId}")
    public ResponseEntity<DocumentDto> updateDocument(@AuthenticationPrincipal User currentUser, @PathVariable Long documentId, @Valid @RequestBody CreateDocumentRequestDto request) {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new IllegalArgumentException("Document not found"));

        if (!document.getUser().getId().equals(currentUser.getId())) {
            return ResponseEntity.status(403).build(); // Forbidden
        }

        document.setDocumentType(request.getDocumentType());
        document.setDocumentNumber(request.getDocumentNumber());
        document.setIssueDate(request.getIssueDate());
        document.setExpiryDate(request.getExpiryDate());
        document.setIssuingCountry(request.getIssuingCountry());

        Document updatedDocument = documentRepository.save(document);
        return ResponseEntity.ok(new DocumentDto(updatedDocument));
    }

    @PreAuthorize("hasRole('ROLE_PASSENGER')")
    @DeleteMapping("/documents/{documentId}")
    public ResponseEntity<?> deleteDocument(@AuthenticationPrincipal User currentUser, @PathVariable Long documentId) {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new IllegalArgumentException("Document not found"));

        if (!document.getUser().getId().equals(currentUser.getId())) {
            return ResponseEntity.status(403).build(); // Forbidden
        }

        documentRepository.delete(document);
        return ResponseEntity.ok("Document deleted successfully");
    }

    // Passenger Profile Endpoints

    @PreAuthorize("hasRole('ROLE_PASSENGER')")
    @PostMapping("/passengers")
    public ResponseEntity<PassengerProfileDto> addPassengerProfile(@AuthenticationPrincipal User currentUser, @Valid @RequestBody CreatePassengerProfileRequestDto request) {
        PassengerProfile profile = new PassengerProfile(
                currentUser,
                request.getFirstName(),
                request.getLastName(),
                request.getDateOfBirth(),
                request.getGender(),
                request.getDocumentNumber(),
                request.getFrequentFlyerNumber(),
                request.getMealPreference(),
                request.getSeatPreference(),
                request.getSpecialAssistance()
        );
        PassengerProfile savedProfile = passengerProfileRepository.save(profile);
        return ResponseEntity.ok(new PassengerProfileDto(savedProfile));
    }

    @PreAuthorize("hasRole('ROLE_PASSENGER')")
    @PutMapping("/passengers/{passengerId}")
    public ResponseEntity<PassengerProfileDto> updatePassengerProfile(@AuthenticationPrincipal User currentUser, @PathVariable Long passengerId, @Valid @RequestBody CreatePassengerProfileRequestDto request) {
        PassengerProfile profile = passengerProfileRepository.findById(passengerId)
                .orElseThrow(() -> new IllegalArgumentException("Passenger profile not found"));

        if (!profile.getUser().getId().equals(currentUser.getId())) {
            return ResponseEntity.status(403).build(); // Forbidden
        }

        profile.setFirstName(request.getFirstName());
        profile.setLastName(request.getLastName());
        profile.setDateOfBirth(request.getDateOfBirth());
        profile.setGender(request.getGender());
        profile.setDocumentNumber(request.getDocumentNumber());
        profile.setFrequentFlyerNumber(request.getFrequentFlyerNumber());
        profile.setMealPreference(request.getMealPreference());
        profile.setSeatPreference(request.getSeatPreference());
        profile.setSpecialAssistance(request.getSpecialAssistance());

        PassengerProfile updatedProfile = passengerProfileRepository.save(profile);
        return ResponseEntity.ok(new PassengerProfileDto(updatedProfile));
    }

    @PreAuthorize("hasRole('ROLE_PASSENGER')")
    @DeleteMapping("/passengers/{passengerId}")
    public ResponseEntity<?> deletePassengerProfile(@AuthenticationPrincipal User currentUser, @PathVariable Long passengerId) {
        PassengerProfile profile = passengerProfileRepository.findById(passengerId)
                .orElseThrow(() -> new IllegalArgumentException("Passenger profile not found"));

        if (!profile.getUser().getId().equals(currentUser.getId())) {
            return ResponseEntity.status(403).build(); // Forbidden
        }

        passengerProfileRepository.delete(profile);
        return ResponseEntity.ok("Passenger profile deleted successfully");
    }
}
