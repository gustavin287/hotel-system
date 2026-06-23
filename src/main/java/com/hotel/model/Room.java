package com.hotel.model;

public class Room {

    private int id;
    private String number;
    private String type;
    private double dailyRate;
    private String status;

    public Room() {
    }

    public Room(int id, String number, String type, double dailyRate, String status) {
        this.id = id;
        this.number = number;
        this.type = type;
        this.dailyRate = dailyRate;
        this.status = status;
    }

    public Room(String number, String type, double dailyRate, String status) {
        this.number = number;
        this.type = type;
        this.dailyRate = dailyRate;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }


    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }


    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }


    public double getDailyRate() {
        return dailyRate;
    }

    public void setDailyRate(double dailyRate) {
        this.dailyRate = dailyRate;
    }


    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Room " + number + " - " + type + " - R$ " + dailyRate;
    }
}