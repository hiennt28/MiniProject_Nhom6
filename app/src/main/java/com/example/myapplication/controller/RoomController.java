package com.example.myapplication.controller;

import com.example.myapplication.model.Room;
import java.util.ArrayList;
import java.util.List;

public class RoomController {

    private List<Room> roomList;

    public RoomController() {
        roomList = new ArrayList<>();
        loadSampleData();
    }

    private void loadSampleData() {
        roomList.add(new Room("P001", "Phòng 101", 2500000, false, "", "", 0));
        roomList.add(new Room("P002", "Phòng 102", 3200000, true,  "Nguyễn Văn A", "0901234567", 1));
        roomList.add(new Room("P003", "Phòng 201", 2800000, true,  "Trần Thị B",   "0912345678", 2));
        roomList.add(new Room("P004", "Phòng 202", 2600000, false, "", "", 3));
        roomList.add(new Room("P005", "Phòng 301", 3800000, true,  "Lê Văn C",     "0923456789", 4));
        roomList.add(new Room("P006", "Phòng 302", 1900000, false, "", "", 5));
        roomList.add(new Room("P007", "Phòng 401", 4500000, true,  "Phạm Thị D",   "0934567890", 6));
        roomList.add(new Room("P008", "Phòng 402", 1700000, false, "", "", 7));
        roomList.add(new Room("P009", "Phòng 501", 3000000, true,  "Hoàng Văn E",  "0945678901", 8));
        roomList.add(new Room("P010", "Phòng 502", 2200000, false, "", "", 9));
    }

    // CREATE
    public boolean addRoom(Room room) {
        if (isRoomIdExists(room.getRoomId())) return false;
        roomList.add(room);
        return true;
    }

    // READ
    public List<Room> getAllRooms()      { return roomList; }

    // READ – lọc còn trống
    public List<Room> getAvailableRooms() {
        List<Room> result = new ArrayList<>();
        for (Room r : roomList) if (!r.isOccupied()) result.add(r);
        return result;
    }

    // READ – lọc đã thuê
    public List<Room> getOccupiedRooms() {
        List<Room> result = new ArrayList<>();
        for (Room r : roomList) if (r.isOccupied()) result.add(r);
        return result;
    }


    public List<Room> filterRooms(int statusFilter, String keyword) {
        List<Room> result = new ArrayList<>();
        String kw = (keyword != null) ? keyword.trim().toLowerCase() : "";
        for (Room r : roomList) {
            // lọc tình trạng
            if (statusFilter == 1 && r.isOccupied())  continue;
            if (statusFilter == 2 && !r.isOccupied()) continue;
            // tìm kiếm theo tên / mã
            if (!kw.isEmpty()
                    && !r.getRoomName().toLowerCase().contains(kw)
                    && !r.getRoomId().toLowerCase().contains(kw)) continue;
            result.add(r);
        }
        return result;
    }

    public Room getRoomByPosition(int position) {
        if (position >= 0 && position < roomList.size()) return roomList.get(position);
        return null;
    }

    public int getRealPosition(Room room) { return roomList.indexOf(room); }

    // UPDATE
    public boolean updateRoom(int position, Room updated) {
        if (position >= 0 && position < roomList.size()) {
            roomList.set(position, updated);
            return true;
        }
        return false;
    }

    // DELETE
    public boolean deleteRoom(int position) {
        if (position >= 0 && position < roomList.size()) {
            roomList.remove(position);
            return true;
        }
        return false;
    }

    public boolean isRoomIdExists(String roomId) {
        for (Room r : roomList)
            if (r.getRoomId().equalsIgnoreCase(roomId)) return true;
        return false;
    }

    public boolean isRoomIdExistsExcept(String roomId, String exceptId) {
        for (Room r : roomList)
            if (r.getRoomId().equalsIgnoreCase(roomId)
                    && !r.getRoomId().equalsIgnoreCase(exceptId)) return true;
        return false;
    }

    public int getRoomCount()      { return roomList.size(); }
    public int getAvailableCount() { return getAvailableRooms().size(); }
    public int getOccupiedCount()  { return getOccupiedRooms().size(); }
}