package com.hotel.dao;

import com.hotel.model.Guest;
import com.hotel.model.Reservation;
import com.hotel.model.Room;
import com.hotel.utils.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReservationDAOImpl implements ReservationDAO {

    @Override
    public void checkIn(Reservation reservation) {
        String sql = """
                INSERT INTO reservations 
                (guest_id, room_id, check_in_date, status)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, reservation.getGuest().getId());
            statement.setInt(2, reservation.getRoom().getId());
            statement.setDate(3, Date.valueOf(reservation.getCheckInDate()));
            statement.setString(4, reservation.getStatus());

            statement.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Error performing check-in.");
            e.printStackTrace();
        }
    }

    @Override
    public void checkOut(Reservation reservation) {
        String sql = """
                UPDATE reservations 
                SET check_out_date = ?, total_amount = ?, status = ?
                WHERE id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setDate(1, Date.valueOf(reservation.getCheckOutDate()));
            statement.setDouble(2, reservation.getTotalAmount());
            statement.setString(3, reservation.getStatus());
            statement.setInt(4, reservation.getId());

            statement.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Error performing check-out.");
            e.printStackTrace();
        }
    }

    @Override
    public List<Reservation> listAll() {
        List<Reservation> reservations = new ArrayList<>();

        String sql = """
                SELECT 
                    r.id AS reservation_id,
                    r.check_in_date,
                    r.check_out_date,
                    r.total_amount,
                    r.status AS reservation_status,
                    
                    g.id AS guest_id,
                    g.name AS guest_name,
                    g.cpf AS guest_cpf,
                    g.phone AS guest_phone,
                    g.email AS guest_email,
                    
                    ro.id AS room_id,
                    ro.number AS room_number,
                    ro.type AS room_type,
                    ro.daily_rate,
                    ro.status AS room_status
                    
                FROM reservations r
                INNER JOIN guests g ON r.guest_id = g.id
                INNER JOIN rooms ro ON r.room_id = ro.id
                ORDER BY r.id
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                reservations.add(buildReservation(resultSet));
            }

        } catch (SQLException e) {
            System.out.println("Error listing reservations.");
            e.printStackTrace();
        }

        return reservations;
    }

    @Override
    public List<Reservation> searchByGuestName(String guestName) {
        List<Reservation> reservations = new ArrayList<>();

        String sql = """
                SELECT 
                    r.id AS reservation_id,
                    r.check_in_date,
                    r.check_out_date,
                    r.total_amount,
                    r.status AS reservation_status,
                    
                    g.id AS guest_id,
                    g.name AS guest_name,
                    g.cpf AS guest_cpf,
                    g.phone AS guest_phone,
                    g.email AS guest_email,
                    
                    ro.id AS room_id,
                    ro.number AS room_number,
                    ro.type AS room_type,
                    ro.daily_rate,
                    ro.status AS room_status
                    
                FROM reservations r
                INNER JOIN guests g ON r.guest_id = g.id
                INNER JOIN rooms ro ON r.room_id = ro.id
                WHERE LOWER(g.name) LIKE LOWER(?)
                ORDER BY r.id
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, "%" + guestName + "%");

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    reservations.add(buildReservation(resultSet));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error searching reservation by guest name.");
            e.printStackTrace();
        }

        return reservations;
    }

    @Override
    public Reservation findById(int id) {
        String sql = """
                SELECT 
                    r.id AS reservation_id,
                    r.check_in_date,
                    r.check_out_date,
                    r.total_amount,
                    r.status AS reservation_status,
                    
                    g.id AS guest_id,
                    g.name AS guest_name,
                    g.cpf AS guest_cpf,
                    g.phone AS guest_phone,
                    g.email AS guest_email,
                    
                    ro.id AS room_id,
                    ro.number AS room_number,
                    ro.type AS room_type,
                    ro.daily_rate,
                    ro.status AS room_status
                    
                FROM reservations r
                INNER JOIN guests g ON r.guest_id = g.id
                INNER JOIN rooms ro ON r.room_id = ro.id
                WHERE r.id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return buildReservation(resultSet);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error finding reservation by id.");
            e.printStackTrace();
        }

        return null;
    }

    @Override
    public List<Reservation> listActiveReservations() {
        List<Reservation> reservations = new ArrayList<>();

        String sql = """
            SELECT 
                r.id AS reservation_id,
                r.check_in_date,
                r.check_out_date,
                r.total_amount,
                r.status AS reservation_status,
                
                g.id AS guest_id,
                g.name AS guest_name,
                g.cpf AS guest_cpf,
                g.phone AS guest_phone,
                g.email AS guest_email,
                
                ro.id AS room_id,
                ro.number AS room_number,
                ro.type AS room_type,
                ro.daily_rate,
                ro.status AS room_status
                
            FROM reservations r
            INNER JOIN guests g ON r.guest_id = g.id
            INNER JOIN rooms ro ON r.room_id = ro.id
            WHERE r.status = 'Active'
            ORDER BY r.id
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                reservations.add(buildReservation(resultSet));
            }

        } catch (SQLException e) {
            System.out.println("Error listing active reservations.");
            e.printStackTrace();
        }

        return reservations;
    }

    private Reservation buildReservation(ResultSet resultSet) throws SQLException {
        Guest guest = new Guest();

        guest.setId(resultSet.getInt("guest_id"));
        guest.setName(resultSet.getString("guest_name"));
        guest.setCpf(resultSet.getString("guest_cpf"));
        guest.setPhone(resultSet.getString("guest_phone"));
        guest.setEmail(resultSet.getString("guest_email"));

        Room room = new Room();

        room.setId(resultSet.getInt("room_id"));
        room.setNumber(resultSet.getString("room_number"));
        room.setType(resultSet.getString("room_type"));
        room.setDailyRate(resultSet.getDouble("daily_rate"));
        room.setStatus(resultSet.getString("room_status"));

        Reservation reservation = new Reservation();

        reservation.setId(resultSet.getInt("reservation_id"));
        reservation.setGuest(guest);
        reservation.setRoom(room);
        reservation.setCheckInDate(resultSet.getDate("check_in_date").toLocalDate());

        Date checkOutDate = resultSet.getDate("check_out_date");

        if (checkOutDate != null) {
            reservation.setCheckOutDate(checkOutDate.toLocalDate());
        }

        reservation.setTotalAmount(resultSet.getDouble("total_amount"));
        reservation.setStatus(resultSet.getString("reservation_status"));

        return reservation;
    }
}