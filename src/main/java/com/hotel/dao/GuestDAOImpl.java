package com.hotel.dao;

import com.hotel.model.Guest;
import com.hotel.utils.DatabaseConnection;
import com.hotel.utils.DuplicateCpfException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GuestDAOImpl implements GuestDAO {

    @Override
    public void insert(Guest guest) {
        String sql = "INSERT INTO guests (name, cpf, phone, email) VALUES (?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, guest.getName());
            statement.setString(2, guest.getCpf());
            statement.setString(3, guest.getPhone());
            statement.setString(4, guest.getEmail());

            statement.executeUpdate();

        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new DuplicateCpfException("This CPF is already registered.");
            }

            System.out.println("Error inserting guest.");
            e.printStackTrace();

            throw new RuntimeException("Error inserting guest.", e);
        }
    }

    @Override
    public void update(Guest guest) {
        String sql = "UPDATE guests SET name = ?, cpf = ?, phone = ?, email = ? WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, guest.getName());
            statement.setString(2, guest.getCpf());
            statement.setString(3, guest.getPhone());
            statement.setString(4, guest.getEmail());
            statement.setInt(5, guest.getId());

            statement.executeUpdate();

        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new DuplicateCpfException("This CPF is already registered.");
            }

            System.out.println("Error updating guest.");
            e.printStackTrace();

            throw new RuntimeException("Error updating guest.", e);
        }
    }

    @Override
    public void delete(int id) {
        String sql = "DELETE FROM guests WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);
            statement.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Error deleting guest.");
            e.printStackTrace();
        }
    }

    @Override
    public List<Guest> listAll() {
        List<Guest> guests = new ArrayList<>();

        String sql = "SELECT * FROM guests ORDER BY id";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                Guest guest = new Guest();

                guest.setId(resultSet.getInt("id"));
                guest.setName(resultSet.getString("name"));
                guest.setCpf(resultSet.getString("cpf"));
                guest.setPhone(resultSet.getString("phone"));
                guest.setEmail(resultSet.getString("email"));

                guests.add(guest);
            }

        } catch (SQLException e) {
            System.out.println("Error listing guests.");
            e.printStackTrace();
        }

        return guests;
    }

    @Override
    public Guest findById(int id) {
        String sql = "SELECT * FROM guests WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    Guest guest = new Guest();

                    guest.setId(resultSet.getInt("id"));
                    guest.setName(resultSet.getString("name"));
                    guest.setCpf(resultSet.getString("cpf"));
                    guest.setPhone(resultSet.getString("phone"));
                    guest.setEmail(resultSet.getString("email"));

                    return guest;
                }
            }

        } catch (SQLException e) {
            System.out.println("Error finding guest by id.");
            e.printStackTrace();
        }

        return null;
    }

    @Override
    public List<Guest> searchByName(String name) {
        List<Guest> guests = new ArrayList<>();

        String sql = "SELECT * FROM guests WHERE LOWER(name) LIKE LOWER(?) ORDER BY name";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, "%" + name + "%");

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Guest guest = new Guest();

                    guest.setId(resultSet.getInt("id"));
                    guest.setName(resultSet.getString("name"));
                    guest.setCpf(resultSet.getString("cpf"));
                    guest.setPhone(resultSet.getString("phone"));
                    guest.setEmail(resultSet.getString("email"));

                    guests.add(guest);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error searching guest by name.");
            e.printStackTrace();
        }

        return guests;
    }
}