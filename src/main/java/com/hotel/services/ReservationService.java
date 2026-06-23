package com.hotel.services;

import com.hotel.dao.ReservationDAO;
import com.hotel.dao.ReservationDAOImpl;
import com.hotel.dao.RoomDAO;
import com.hotel.dao.RoomDAOImpl;
import com.hotel.model.Reservation;
import com.hotel.model.Room;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class ReservationService {

    private final ReservationDAO reservationDAO;
    private final RoomDAO roomDAO;

    public ReservationService() {
        this.reservationDAO = new ReservationDAOImpl();
        this.roomDAO = new RoomDAOImpl();
    }

    public void performCheckIn(Reservation reservation) {
        if (reservation == null) {
            throw new IllegalArgumentException("Reservation cannot be null.");
        }

        if (reservation.getGuest() == null) {
            throw new IllegalArgumentException("Guest is required.");
        }

        if (reservation.getRoom() == null) {
            throw new IllegalArgumentException("Room is required.");
        }

        if (reservation.getCheckInDate() == null) {
            throw new IllegalArgumentException("Check-in date is required.");
        }

        Room room = reservation.getRoom();

        if (!"Available".equals(room.getStatus())) {
            throw new IllegalArgumentException("Room is not available.");
        }

        reservation.setStatus("Active");

        reservationDAO.checkIn(reservation);
        roomDAO.updateStatus(room.getId(), "Occupied");
    }

    public void performCheckOut(Reservation reservation, LocalDate checkOutDate) {
        if (reservation == null) {
            throw new IllegalArgumentException("Reservation cannot be null.");
        }

        if (reservation.getRoom() == null) {
            throw new IllegalArgumentException("Room is required.");
        }

        if (reservation.getCheckInDate() == null) {
            throw new IllegalArgumentException("Check-in date is required.");
        }

        if (checkOutDate == null) {
            throw new IllegalArgumentException("Check-out date is required.");
        }

        if (!checkOutDate.isAfter(reservation.getCheckInDate())) {
            throw new IllegalArgumentException("Check-out date must be after check-in date.");
        }

        double totalAmount = calculateTotal(
                reservation.getCheckInDate(),
                checkOutDate,
                reservation.getRoom().getDailyRate()
        );

        reservation.setCheckOutDate(checkOutDate);
        reservation.setTotalAmount(totalAmount);
        reservation.setStatus("Finished");

        reservationDAO.checkOut(reservation);
        roomDAO.updateStatus(reservation.getRoom().getId(), "Available");
    }

    public double calculateTotal(LocalDate checkInDate, LocalDate checkOutDate, double dailyRate) {
        long days = ChronoUnit.DAYS.between(checkInDate, checkOutDate);

        if (days <= 0) {
            throw new IllegalArgumentException("Number of days must be greater than zero.");
        }

        return days * dailyRate;
    }
}