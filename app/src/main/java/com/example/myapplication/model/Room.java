package com.example.myapplication.model;

public class Room {
    private String roomId;
    private String roomName;
    private double price;
    private boolean isOccupied;
    private String tenantName;
    private String phoneNumber;
    private int imageIndex; // 0–9, chọn ảnh image1..image10

    public Room() {}

    public Room(String roomId, String roomName, double price, boolean isOccupied,
                String tenantName, String phoneNumber, int imageIndex) {
        this.roomId      = roomId;
        this.roomName    = roomName;
        this.price       = price;
        this.isOccupied  = isOccupied;
        this.tenantName  = tenantName;
        this.phoneNumber = phoneNumber;
        this.imageIndex  = imageIndex;
    }

    public String getRoomId()            { return roomId; }
    public void   setRoomId(String v)    { this.roomId = v; }

    public String getRoomName()          { return roomName; }
    public void   setRoomName(String v)  { this.roomName = v; }

    public double getPrice()             { return price; }
    public void   setPrice(double v)     { this.price = v; }

    public boolean isOccupied()          { return isOccupied; }
    public void    setOccupied(boolean v){ this.isOccupied = v; }

    public String getTenantName()           { return tenantName; }
    public void   setTenantName(String v)   { this.tenantName = v; }

    public String getPhoneNumber()          { return phoneNumber; }
    public void   setPhoneNumber(String v)  { this.phoneNumber = v; }

    public int  getImageIndex()          { return imageIndex; }
    public void setImageIndex(int v)     { this.imageIndex = v; }

    public String getStatusText() {
        return isOccupied ? "Đã thuê" : "Còn trống";
    }
}