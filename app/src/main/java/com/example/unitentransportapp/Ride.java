package com.example.unitentransportapp;

public class Ride {
    private String destination;
    private String passengers;
    private String plate;
    private String details;
    private String price;
    private String documentId;
    private String type; // "request" or "offer"

    public Ride() {} // Needed for Firestore

    // Getters and setters
    public String getDocumentId() { return documentId; }
    public void setDocumentId(String documentId) { this.documentId = documentId; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }

    public String getPassengers() { return passengers; }
    public void setPassengers(String passengers) { this.passengers = passengers; }

    public String getPlate() { return plate; }
    public void setPlate(String plate) { this.plate = plate; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }

    public String getPrice() { return price; }
    public void setPrice(String price) { this.price = price; }
}
