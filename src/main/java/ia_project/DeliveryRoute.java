/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ia_project;

import java.util.LinkedList;

/**
 *
 * @author olena
 */
public class DeliveryRoute {

    private int minDistance;
    private int routeID;
    private int types;
    public static String[] path;
    public static LinkedList<DeliveryData> deliveries;

    // Constructor that takes a route ID, minimum distance, and route types
    public DeliveryRoute(int id, int d, int t) {
        routeID = id;
        minDistance = d;
        types = t;
    }

    // Default constructor
    public DeliveryRoute() {
    }

    // Constructor that takes a minimum distance and a linked list of delivery data
    public DeliveryRoute(int minDistance, LinkedList<DeliveryData> deliveries) {
        this.minDistance = minDistance;
        this.deliveries = deliveries;
    }

    // Returns the minimum distance of the delivery route
    public int getMinDistance() {
        return minDistance;
    }

    // Returns the route ID of the delivery route
    public int getRouteID() {
        return routeID;
    }

    // Returns the types of deliveries for the delivery route
    public int getRouteTypes() {
        return types;
    }

    // Sets the path for the delivery route based on a set of locations and permutations
    public void setPath(String[] locations, int[][] permutations, int index) {
        path = new String[5];
        path[0] = locations[0];
        for (int i = 0; i < 4; i++) {
            path[i + 1] = locations[permutations[index][i]];
        }
    }

    // Returns the delivery types for the delivery route
    public int getTypes() {
        int ret = 0;
        for (int i = 0; i < 4; i++) {
            ret |= deliveries.get(i).prioritise();
        }
        return ret;
    }

    // Sets the linked list of delivery data for the delivery route
    public static void setLinkedList(LinkedList<DeliveryData> inputList) {
        deliveries = inputList;
    }

    // Returns the path for the delivery route
    public String[] getPath() {
        return path;
    }

    // Returns the distance of the delivery route
    public int getDistance() {
        return minDistance;
    }

}
