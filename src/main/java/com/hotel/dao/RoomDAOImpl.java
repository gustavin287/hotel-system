package com.hotel.dao;

import com.hotel.model.Room;
import com.hotel.utils.DatabaseConnection;
import com.hotel.utils.DuplicateRoomNumberException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RoomDAOImpl implements RoomDAO {

    @Override
    public void insert(Room room) {
        String sql = "INSERT INTO rooms (number, type, daily_rate, status) VALUES (?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, room.getNumber());
            statement.setString(2, room.getType());
            statement.setDouble(3, room.getDailyRate());
            statement.setString(4, room.getStatus());

            statement.executeUpdate();

        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new DuplicateRoomNumberException("This room number is already registered.");
            }

            System.out.println("Error inserting room.");
            e.printStackTrace();

            throw new RuntimeException("Error inserting room.", e);
        }
    }

    @Override
    public void update(Room room) {
        String sql = "UPDATE rooms SET number = ?, type = ?, daily_rate = ?, status = ? WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, room.getNumber());
            statement.setString(2, room.getType());
            statement.setDouble(3, room.getDailyRate());
            statement.setString(4, room.getStatus());
            statement.setInt(5, room.getId());

            statement.executeUpdate();

        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new DuplicateRoomNumberException("This room number is already registered.");
            }

            System.out.println("Error updating room.");
            e.printStackTrace();

            throw new RuntimeException("Error updating room.", e);
        }
    }

    @Override
    public void delete(int id) {
        String sql = "DELETE FROM rooms WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);
            statement.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Error deleting room.");
            e.printStackTrace();
        }
    }

    @Override
    public List<Room> listAll() {
        List<Room> rooms = new ArrayList<>();

        String sql = "SELECT * FROM rooms ORDER BY id";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                Room room = new Room();

                room.setId(resultSet.getInt("id"));
                room.setNumber(resultSet.getString("number"));
                room.setType(resultSet.getString("type"));
                room.setDailyRate(resultSet.getDouble("daily_rate"));
                room.setStatus(resultSet.getString("status"));

                rooms.add(room);
            }

        } catch (SQLException e) {
            System.out.println("Error listing rooms.");
            e.printStackTrace();
        }

        return rooms;
    }

    @Override
    public Room findById(int id) {
        String sql = "SELECT * FROM rooms WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    Room room = new Room();

                    room.setId(resultSet.getInt("id"));
                    room.setNumber(resultSet.getString("number"));
                    room.setType(resultSet.getString("type"));
                    room.setDailyRate(resultSet.getDouble("daily_rate"));
                    room.setStatus(resultSet.getString("status"));

                    return room;
                }
            }

        } catch (SQLException e) {
            System.out.println("Error finding room by id.");
            e.printStackTrace();
        }

        return null;
    }

    @Override
    public List<Room> listAvailableRooms() {
        List<Room> rooms = new ArrayList<>();

        String sql = "SELECT * FROM rooms WHERE status = 'Available' ORDER BY number";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                Room room = new Room();

                room.setId(resultSet.getInt("id"));
                room.setNumber(resultSet.getString("number"));
                room.setType(resultSet.getString("type"));
                room.setDailyRate(resultSet.getDouble("daily_rate"));
                room.setStatus(resultSet.getString("status"));

                rooms.add(room);
            }

        } catch (SQLException e) {
            System.out.println("Error listing available rooms.");
            e.printStackTrace();
        }

        return rooms;
    }

    @Override
    public void updateStatus(int roomId, String status) {
        String sql = "UPDATE rooms SET status = ? WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, status);
            statement.setInt(2, roomId);

            statement.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Error updating room status.");
            e.printStackTrace();
        }
    }
}