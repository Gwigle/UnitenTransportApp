package com.example.unitentransportapp;

/**
 * Model class representing a Ride (Request or Offer).
 * Suppressing unused warnings as methods are used by Firestore reflection.
 */
@SuppressWarnings("unused")
public class Ride {
    private String destination;
    private String passengers;
    private String plate;
    private String details;
    private String price;
    private String documentId;
    private String type; // "request" or "offer"

    // Default constructor required for Firestore data mapping
    public Ride() {}

    // Getter for the Firestore document ID
    public String getDocumentId() { return documentId; }
    // Setter for the Firestore document ID
    public void setDocumentId(String documentId) { this.documentId = documentId; }

    // Getter for the entry type (request or offer)
    public String getType() { return type; }
    // Setter for the entry type (request or offer)
    public void setType(String type) { this.type = type; }

    // Getter for ride destination
    public String getDestination() { return destination; }
    // Setter for ride destination
    public void setDestination(String destination) { this.destination = destination; }

    // Getter for number of passengers
    public String getPassengers() { return passengers; }
    // Setter for number of passengers
    public void setPassengers(String passengers) { this.passengers = passengers; }

    // Getter for car plate number
    public String getPlate() { return plate; }
    // Setter for car plate number
    public void setPlate(String plate) { this.plate = plate; }

    // Getter for car type and colour
    public String getDetails() { return details; }
    // Setter for car type and colour
    public void setDetails(String details) { this.details = details; }

    // Getter for ride price
    public String getPrice() { return price; }
    // Setter for ride price
    public void setPrice(String price) { this.price = price; }
}
