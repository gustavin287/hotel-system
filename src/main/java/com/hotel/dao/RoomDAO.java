package com.hotel.dao;

import com.hotel.model.Room;
import java.util.List;

public interface RoomDAO {

    void insert(Room room);

    void update(Room room);

    void delete(int id);

    List<Room> listAll();

    Room findById(int id);

    List<Room> listAvailableRooms();

    void updateStatus(int roomId, String status);
}