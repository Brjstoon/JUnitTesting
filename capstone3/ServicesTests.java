package com.example.capstone3;

import com.example.capstone3.DTO.Out.ReservationDTOOut;
import com.example.capstone3.Enums.ApartmentStatus;
import com.example.capstone3.Enums.ContractStatus;
import com.example.capstone3.Enums.ReservationStatus;
import com.example.capstone3.Models.*;
import com.example.capstone3.Repository.*;
import com.example.capstone3.Service.ReservationService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ServicesTests {

    @InjectMocks
    ReservationService reservationService;

    @Mock
    ReservationRepository reservationRepository;

    @Mock
    ApartmentRepository apartmentRepository;

    @Mock
    ContractRepository contractRepository;

    @Mock
    OwnerRepository ownerRepository;

    @Mock
    UserRepository userRepository;

    Owner owner;
    User user;
    Apartment apartment;
    Reservation reservation1, reservation2, reservation3;
    List<Reservation> reservations;

    @BeforeEach
    void setUp() {
        owner = new Owner();
        owner.setId(1);
        owner.setFullName("Ahmed");
        owner.setEmail("ahmed@email.com");
        owner.setPhoneNumber("0501234567");
        owner.setCommercialRegistrationNumber("1234567890");

        user = new User();
        user.setId(1);
        user.setFullName("Majd");
        user.setEmail("majd@email.com");
        user.setPhoneNumber("0557654321");
        user.setGender("MALE");
        user.setChildrenCount(0);

        apartment = new Apartment();
        apartment.setId(1);
        apartment.setOwner(owner);
        apartment.setStatus(ApartmentStatus.AVAILABLE);
        apartment.setMonthlyRent(3000.0);
        apartment.setNegotiable(false);
        apartment.setBedrooms(2);
        apartment.setBathrooms(1);
        apartment.setArea(80.0);

        reservation1 = new Reservation();
        reservation1.setId(1);
        reservation1.setApartment(apartment);
        reservation1.setUser(user);
        reservation1.setStatus(ReservationStatus.PENDING);
        reservation1.setRequestedStartDate(LocalDate.now().plusDays(7));
        reservation1.setRentalMonths(3);
        reservation1.setCreatedAt(LocalDateTime.now());

        reservation2 = new Reservation();
        reservation2.setId(2);
        reservation2.setApartment(apartment);
        reservation2.setUser(user);
        reservation2.setStatus(ReservationStatus.PENDING);
        reservation2.setRequestedStartDate(LocalDate.now().plusDays(14));
        reservation2.setRentalMonths(6);
        reservation2.setCreatedAt(LocalDateTime.now());

        reservation3 = new Reservation();
        reservation3.setId(3);
        reservation3.setApartment(apartment);
        reservation3.setUser(user);
        reservation3.setStatus(ReservationStatus.APPROVED);
        reservation3.setRequestedStartDate(LocalDate.now().plusDays(1));
        reservation3.setRentalMonths(12);
        reservation3.setCreatedAt(LocalDateTime.now());

        reservations = new ArrayList<>();
        reservations.add(reservation1);
        reservations.add(reservation2);
        reservations.add(reservation3);
    }

    // Test 1: getPendingReservations returns list when pending reservations exist
    @Test
    public void getPendingReservationsTest() {
        List<Reservation> pending = List.of(reservation1, reservation2);
        when(reservationRepository.findReservationsByStatus(ReservationStatus.PENDING))
                .thenReturn(pending);

        List<ReservationDTOOut> result = reservationService.getPendingReservations();

        Assertions.assertEquals(2, result.size());
        verify(reservationRepository, times(1)).findReservationsByStatus(ReservationStatus.PENDING);
    }

    // Test 2: getOwnerPendingReservations returns list for valid owner
    @Test
    public void getOwnerPendingReservationsTest() {
        List<Reservation> pending = List.of(reservation1, reservation2);
        when(ownerRepository.findOwnerById(owner.getId())).thenReturn(owner);
        when(reservationRepository.findReservationsByStatusAndApartment_OwnerId(
                ReservationStatus.PENDING, owner.getId())).thenReturn(pending);

        List<ReservationDTOOut> result = reservationService.getOwnerPendingReservations(owner.getId());

        Assertions.assertEquals(2, result.size());
        verify(ownerRepository, times(1)).findOwnerById(owner.getId());
        verify(reservationRepository, times(1))
                .findReservationsByStatusAndApartment_OwnerId(ReservationStatus.PENDING, owner.getId());
    }

    // Test 3: getOwnerPendingReservations throws exception when owner not found
    @Test
    public void getOwnerPendingReservations_OwnerNotFoundTest() {
        when(ownerRepository.findOwnerById(99)).thenReturn(null);

        Assertions.assertThrows(Exception.class,
                () -> reservationService.getOwnerPendingReservations(99));
        verify(ownerRepository, times(1)).findOwnerById(99);
    }

    // Test 4: acceptReservation successfully approves a pending reservation
    @Test
    public void acceptReservationTest() {
        when(reservationRepository.findReservationById(reservation1.getId())).thenReturn(reservation1);
        when(apartmentRepository.findApartmentById(apartment.getId())).thenReturn(apartment);
        when(reservationRepository.existsByApartment_IdAndStatusAndIdNot(
                apartment.getId(), ReservationStatus.APPROVED, reservation1.getId())).thenReturn(false);
        when(contractRepository.existsByApartmentAndStatus(
                apartment.getId(), ContractStatus.ACTIVE)).thenReturn(false);
        when(reservationRepository.findReservationsByApartment_IdAndStatus(
                apartment.getId(), ReservationStatus.PENDING)).thenReturn(List.of(reservation1));

        reservationService.acceptReservation(owner.getId(), reservation1.getId());

        Assertions.assertEquals(ReservationStatus.APPROVED, reservation1.getStatus());
        Assertions.assertEquals(ApartmentStatus.RESERVED, apartment.getStatus());
        verify(reservationRepository, times(1)).save(reservation1);
        verify(apartmentRepository, times(1)).save(apartment);
    }

    // Test 5: acceptReservation throws exception when reservation not found
    @Test
    public void acceptReservation_ReservationNotFoundTest() {
        when(reservationRepository.findReservationById(99)).thenReturn(null);

        Assertions.assertThrows(Exception.class,
                () -> reservationService.acceptReservation(owner.getId(), 99));
        verify(reservationRepository, times(1)).findReservationById(99);
    }
}