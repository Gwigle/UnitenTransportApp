package com.example.unitentransportapp;

/**
 * Model class representing a Ride Request or a Driver Offer.
 */
@SuppressWarnings("unused")
public class Ride {
    private String origin;      // Pick-up location
    private String destination; // Drop-off location
    private String passengers;  // Number of people
    private String plate;       // Driver's car plate
    private String details;     // Additional notes
    private String price;       // Offered price
    private String color;       // Car color
    private String vehicle;     // Car model/type
    private String user;        // Creator's email
    private String documentId;  // Firestore ID
    private String type;        // "request" or "offer"
    private String status;      // "searching", "pending", "booked"
    private String requestId;   // Link between an offer and a request

    public Ride() {}

    // Getters and Setters
    public String getOrigin() { return origin; }
    public void setOrigin(String origin) { this.origin = origin; }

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

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public String getVehicle() { return vehicle; }
    public void setVehicle(String vehicle) { this.vehicle = vehicle; }

    public String getUser() { return user; }
    public void setUser(String user) { this.user = user; }

    public String getDocumentId() { return documentId; }
    public void setDocumentId(String documentId) { this.documentId = documentId; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }
}
