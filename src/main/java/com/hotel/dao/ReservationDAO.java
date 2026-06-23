package com.hotel.dao;

import com.hotel.model.Reservation;
import java.util.List;

public interface ReservationDAO {

    void checkIn(Reservation reservation);

    void checkOut(Reservation reservation);

    List<Reservation> listAll();

    List<Reservation> searchByGuestName(String guestName);

    Reservation findById(int id);

    List<Reservation> listActiveReservations();
}