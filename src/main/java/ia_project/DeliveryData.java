package ia_project;

import java.util.Comparator;

import java.util.Comparator;

public class DeliveryData {

    // Private variables for the different delivery types and details.
    private boolean medicine;
    private boolean protection;
    private boolean food;
    private boolean clothing;
    private boolean personal;
    private boolean tech;
    private int date;
    private String location;
    private String destination;
    private int distance;

    // Getter method to return the date of delivery.
    public int getDate() {
        return date;
    }

    // Getter method to return the location of delivery.
    public String getLocation() {
        return location;
    }

    // Getter method to return the destination of delivery.
    public String getDestination() {
        return destination;
    }

    // Setter method to set the distance of delivery.
    public void setDistance(int distance) {
        this.distance = distance;
    }

    // Getter method to return the distance of delivery.
    public int getDistance() {
        return distance;
    }

    // Constructor to create a DeliveryData object with location, destination, and date.
    public DeliveryData(String l, String d, int dd) {
        this.location = l;
        this.destination = d;
        this.date = dd;
    }

    // Constructor to create a DeliveryData object with all delivery types and details.
    public DeliveryData(boolean medicine, boolean protection, boolean food, boolean clothing, boolean personal, boolean tech, int date, String location, String destination, int distance) {
        this.medicine = medicine;
        this.protection = protection;
        this.food = food;
        this.clothing = clothing;
        this.personal = personal;
        this.tech = tech;
        this.date = date;
        this.location = location;
        this.destination = destination;
        this.distance = distance;
    }

    // Method to calculate the priority of the delivery based on different types.
    public int prioritise() {
        int p = 0;
        if (protection) {
            p |= 0b1000000;
        }
        if (medicine) {
            p |= 0b100000;
        }
        if (clothing) {
            p |= 0b10000;
        }
        if (food) {
            p |= 0b1000;
        }
        if (tech) {
            p |= 0b100;
        }
        if (personal) {
            p |= 0b10;
        }
        return p;
    }

    // Method to return a string representation of the delivery's priority.
    @Override
    public String toString() {
        return String.valueOf(prioritise());
    }
}

// A comparator class to compare DeliveryRoute objects.
class DeliveryComp implements Comparator<DeliveryRoute> {

    // Method to compare two DeliveryRoute objects based on distance and priority.
    public int compare(DeliveryRoute route, DeliveryRoute x) {
        int result = 0;
        result = x.getDistance() - route.getDistance();
        if (x.getDistance() - route.getDistance() < java.lang.Math.abs(10)) {
            result = x.getRouteTypes() - route.getRouteTypes();
        }
        return result;
    }
}
