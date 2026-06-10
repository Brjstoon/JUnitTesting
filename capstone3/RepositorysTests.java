package com.example.capstone3;

import com.example.capstone3.Enums.ApartmentStatus;
import com.example.capstone3.Enums.ReservationStatus;
import com.example.capstone3.Models.*;
import com.example.capstone3.Repository.*;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@ExtendWith(SpringExtension.class)
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class RepositorysTests {

    @Autowired
    ReservationRepository reservationRepository;

    @Autowired
    ApartmentRepository apartmentRepository;

    @Autowired
    UserRepository userRepository;

    @Autowired
    OwnerRepository ownerRepository;

    Owner owner;
    User user;
    Apartment apartment;
    Reservation reservation1, reservation2, reservation3;

    @BeforeEach
    void setUp() {
        owner = new Owner();
        owner.setFullName("Ahmed");
        owner.setEmail("ahmed@email.com");
        owner.setPhoneNumber("0501234567");
        owner.setCommercialRegistrationNumber("1234567890");
        ownerRepository.save(owner);

        user = new User();
        user.setFullName("Majd");
        user.setEmail("majd@email.com");
        user.setPhoneNumber("0557654321");
        user.setGender("MALE");
        user.setChildrenCount(0);
        userRepository.save(user);

        apartment = new Apartment();
        apartment.setOwner(owner);
        apartment.setStatus(ApartmentStatus.AVAILABLE);
        apartment.setMonthlyRent(3000.0);
        apartment.setNegotiable(false);
        apartment.setBedrooms(2);
        apartment.setBathrooms(1);
        apartment.setArea(80.0);
        apartment.setApartmentNumber("A1");
        apartmentRepository.save(apartment);

        reservation1 = new Reservation();
        reservation1.setApartment(apartment);
        reservation1.setUser(user);
        reservation1.setStatus(ReservationStatus.PENDING);
        reservation1.setRequestedStartDate(LocalDate.now().plusDays(7));
        reservation1.setRentalMonths(3);
        reservation1.setCreatedAt(LocalDateTime.now());

        reservation2 = new Reservation();
        reservation2.setApartment(apartment);
        reservation2.setUser(user);
        reservation2.setStatus(ReservationStatus.PENDING);
        reservation2.setRequestedStartDate(LocalDate.now().plusDays(14));
        reservation2.setRentalMonths(6);
        reservation2.setCreatedAt(LocalDateTime.now());

        reservation3 = new Reservation();
        reservation3.setApartment(apartment);
        reservation3.setUser(user);
        reservation3.setStatus(ReservationStatus.APPROVED);
        reservation3.setRequestedStartDate(LocalDate.now().plusDays(1));
        reservation3.setRentalMonths(12);
        reservation3.setCreatedAt(LocalDateTime.now());
    }

    // Test 1: findReservationById returns correct reservation
    @Test
    public void findReservationByIdTest() {
        reservationRepository.save(reservation1);

        Reservation found = reservationRepository.findReservationById(reservation1.getId());

        Assertions.assertThat(found).isNotNull();
        Assertions.assertThat(found.getId()).isEqualTo(reservation1.getId());
    }

    // Test 2: findReservationsByStatus returns only matching status
    @Test
    public void findReservationsByStatusTest() {
        reservationRepository.save(reservation1);
        reservationRepository.save(reservation2);
        reservationRepository.save(reservation3);

        List<Reservation> pending = reservationRepository
                .findReservationsByStatus(ReservationStatus.PENDING);

        Assertions.assertThat(pending.size()).isGreaterThanOrEqualTo(2);
        pending.forEach(r ->
                Assertions.assertThat(r.getStatus()).isEqualTo(ReservationStatus.PENDING));
    }

    // Test 3: findReservationsByStatusAndApartment_OwnerId returns reservations for owner
    @Test
    public void findReservationsByStatusAndOwnerIdTest() {
        reservationRepository.save(reservation1);
        reservationRepository.save(reservation2);

        List<Reservation> result = reservationRepository
                .findReservationsByStatusAndApartment_OwnerId(
                        ReservationStatus.PENDING, owner.getId());

        Assertions.assertThat(result).isNotEmpty();
        result.forEach(r ->
                Assertions.assertThat(r.getApartment().getOwner().getId())
                        .isEqualTo(owner.getId()));
    }

    // Test 4: existsByApartment_IdAndStatusAndIdNot returns true when another approved exists
    @Test
    public void existsByApartmentAndStatusAndIdNotTest() {
        reservationRepository.save(reservation1);
        reservationRepository.save(reservation3);

        boolean exists = reservationRepository.existsByApartment_IdAndStatusAndIdNot(
                apartment.getId(), ReservationStatus.APPROVED, reservation1.getId());

        Assertions.assertThat(exists).isTrue();
    }

    // Test 5: findReservationsByApartment_IdAndStatus returns correct list
    @Test
    public void findReservationsByApartmentIdAndStatusTest() {
        reservationRepository.save(reservation1);
        reservationRepository.save(reservation2);
        reservationRepository.save(reservation3);

        List<Reservation> result = reservationRepository
                .findReservationsByApartment_IdAndStatus(
                        apartment.getId(), ReservationStatus.PENDING);

        Assertions.assertThat(result.size()).isEqualTo(2);
        result.forEach(r ->
                Assertions.assertThat(r.getStatus()).isEqualTo(ReservationStatus.PENDING));
    }
}