package ia_project;

import java.awt.List;
import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DbConnection {

    public static Connection con = null;
    static Statement stm = null;
    static ResultSet rs = null;
    private static String username;
    private static int deliveryID = -1;
    private static int routeID = -1;
    private static int userID = -1;
    private static int minDistance = -1;
    private static int getTypes = -1;
    static LinkedList<DeliveryData> dd = new LinkedList<>();

    public static int setTypes(int t) {
        getTypes = t;
        return getTypes;
    }

    public static int setDistance(int d) {
        minDistance = d;
        return minDistance;
    }
// This function establishes a connection to a SQLite database named Deliveries.db
// It creates four tables in the database if they do not already exist: Deliveries, Users, DeliveryType, and Routes
// The function returns the Connection object that is established after the tables are created

    public static Connection connect() {
        try {
            if (con == null) {
                // Load the JDBC driver for SQLite and connect to the Deliveries database
                Class.forName("org.sqlite.JDBC");
                con = DriverManager.getConnection("jdbc:sqlite:Deliveries.db");
                System.out.println("Connected!");
            }
            // Create a statement object to execute SQL statements
            Statement stm = con.createStatement();
            // Create the Deliveries table if it does not exist
            String sql = "CREATE TABLE IF NOT EXISTS Deliveries (UserID INTEGER , DeliveryID INTEGER)";
            stm.execute(sql);
            System.out.println("Table Deliveries created successfully");
            // Create the Users table if it does not exist
            sql = "CREATE TABLE IF NOT EXISTS Users (UserID INTEGER PRIMARY KEY AUTOINCREMENT, Name TEXT NOT NULL, Surname TEXT NOT NULL, Username TEXT NOT NULL, Password TEXT NOT NULL, Email TEXT NOT NULL UNIQUE)";
            stm.execute(sql);
            System.out.println("Table Users created successfully");
            // Create the DeliveryType table if it does not exist
            sql = "CREATE TABLE IF NOT EXISTS DeliveryType (DeliveryID INTEGER PRIMARY KEY AUTOINCREMENT, Location TEXT NOT NULL, Destination TEXT NOT NULL, DeliveryDate INTEGER, Sequence INTEGER)";
            stm.execute(sql);
            System.out.println("Table DeliveryType created successfully");
            // Create the Routes table if it does not exist
            sql = "CREATE TABLE IF NOT EXISTS Routes (RouteID INTEGER PRIMARY KEY AUTOINCREMENT, DeliveryID INTEGER, Distance INTEGER, Types INTEGER)";
            stm.execute(sql);
            System.out.println("Table Routes created successfully");

        } catch (ClassNotFoundException | SQLException e) {
            // Catch any exceptions and print error messages
            System.out.println(e.getMessage());
        }
        // Return the Connection object
        return con;
    }

    public static void insertDeliveriesWithRoute() {
        PreparedStatement ps = null;
        username = User.getUsername(); // Get the username of the user
        System.out.println("The username is" + username);
        try {
            if (con == null) { // If there is no connection, create a new one
                Class.forName("org.sqlite.JDBC");
                con = DriverManager.getConnection("jdbc:sqlite:Deliveries.db");
                System.out.println("Connected to the database!");
            }
            if (con == null) {
                System.err.println("Failed to connect to the database.");
                return;
            }
            // Get the UserID from the Users table using the username
            String getUserIDQuery = "SELECT UserID FROM Users WHERE Username = ?";
            ps = con.prepareStatement(getUserIDQuery);
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery(); // Execute the query to get the UserID
            if (rs.next()) { // If the query returns a row, get the UserID and print it
                userID = rs.getInt("UserID");
                System.out.println("UserID: " + userID);
            } else { // If the query does not return a row, print an error message and return
                System.err.println("Username not found in the Users table.");
                return;
            }

            // Insert a new route in the Routes table with minDistance and getTypes
            String insertRouteQuery = "INSERT INTO Routes (UserID, Distance, Types) VALUES (?,?,?)";
            ps = con.prepareStatement(insertRouteQuery, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, userID);
            ps.setInt(2, minDistance);
            ps.setInt(3, getTypes);
            int routeInserted = ps.executeUpdate(); // Execute the query to insert the new route
            if (routeInserted > 0) { // If the query inserts a row, print a success message and get the routeID
                System.out.println("Route inserted successfully.");
                ResultSet generatedKeys = ps.getGeneratedKeys();
                if (generatedKeys.next()) {
                    routeID = generatedKeys.getInt(1);
                }
            } else { // If the query does not insert a row, print an error message and return
                System.err.println("Failed to insert a new route.");
                return;
            }

            // Get the last four delivery IDs from the DeliveryType table in ascending order
            String getLastFourDeliveryIDsQuery = "SELECT DeliveryID FROM DeliveryType ORDER BY DeliveryID DESC LIMIT 4";
            ps = con.prepareStatement(getLastFourDeliveryIDsQuery);
            ResultSet deliveryIDsRs = ps.executeQuery(); // Execute the query to get the last four delivery IDs

            // Insert 4 deliveries in the Deliveries table
            String insertDeliveryQuery = "INSERT INTO Deliveries (RouteID, DeliveryID) VALUES (?,?)";
            ps = con.prepareStatement(insertDeliveryQuery);
            while (deliveryIDsRs.next()) { // Loop through the ResultSet of delivery IDs and insert a delivery for each one
                deliveryID = deliveryIDsRs.getInt("DeliveryID");
                ps.setInt(1, routeID);
                ps.setInt(2, deliveryID);
                int deliveryInserted = ps.executeUpdate(); // Execute the query to insert the delivery
                if (deliveryInserted > 0) { // If the query inserts a row, print a success message
                    System.out.println("Delivery inserted successfully.");
                } else { // If the query does not insert a row, print an error message
                    System.err.println("Failed to insert delivery.");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error: " + e.getMessage());
        } catch (ClassNotFoundException ex) {
            Logger.getLogger(DbConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

// This method inserts the delivery details into the DeliveryType table.
    static void insert_delivery_details(String Location, String Destination, int DeliveryDate, int Sequence) {

        PreparedStatement ps = null;
        try {
            if (con == null) {
                Class.forName("org.sqlite.JDBC");
                con = DriverManager.getConnection("jdbc:sqlite:Deliveries.db");
                System.out.println("Connected!");
            }
            if (con == null) {
                System.err.println("failed to connect to database");
                return;
            }

            // Prepare SQL statement to insert data into the DeliveryType table
            String sql = "INSERT INTO DeliveryType (Location, Destination, DeliveryDate, Sequence) VALUES(?,?,?,?)";
            ps = con.prepareStatement(sql);
            ps.setString(1, Location);
            ps.setString(2, Destination);
            ps.setInt(3, DeliveryDate);
            ps.setInt(4, Sequence);
            ps.execute();

            // Display a message after successful insertion of data
            System.out.println("Data has been inserted into the DeliveryType table successfully.");

            // Select DeliveryID and max primary key from the DeliveryType table
            sql = "SELECT DeliveryID, MAX(DeliveryID) FROM DeliveryType";
            ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                deliveryID = rs.getInt("DeliveryID");
                int maxPrimaryKey = rs.getInt("MAX(DeliveryID)");
                System.out.println("DeliveryID: " + deliveryID + ", Max Primary Key: " + maxPrimaryKey);
            }

        } catch (SQLException e) {
            System.err.println("Error in inserting data into the DeliveryType table: " + e.toString());

        } catch (ClassNotFoundException ex) {
            Logger.getLogger(DbConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    //This function gets details about the delivery from the DeliveryType table
    public static LinkedList<DeliveryData> getDeliveryDetails() {
        username = User.getUsername();
        PreparedStatement ps = null;
        try {
            if (con == null) {
                Class.forName("org.sqlite.JDBC");
                con = DriverManager.getConnection("jdbc:sqlite:Deliveries.db");
                System.out.println("Connected to the database!");
            }
            if (con == null) {
                System.err.println("Failed to connect to the database.");
                return dd;
            }

            // Get the UserID from the Users table using the username
            String getUserIDQuery = "SELECT UserID FROM Users WHERE username = ?";
            ps = con.prepareStatement(getUserIDQuery);
            ps.setString(1, username);
            ResultSet userIDRs = ps.executeQuery();
            int userID = -1;
            if (userIDRs.next()) {
                userID = userIDRs.getInt("UserID");
            }
            if (userID == -1) {
                System.err.println("Error: Could not find UserID for username: " + username);
                return dd;
            }

            // Get the delivery details from the DeliveryType table
            String getDeliveryDetailsQuery = "SELECT DT.DeliveryID, DT.Location, DT.Destination, DT.DeliveryDate "
                    + "FROM DeliveryType DT "
                    + "JOIN Deliveries D ON D.DeliveryID = DT.DeliveryID "
                    + "JOIN Routes R ON R.RouteID = D.RouteID "
                    + "WHERE R.UserID = ?";
            ps = con.prepareStatement(getDeliveryDetailsQuery);
            ps.setInt(1, userID);
            ResultSet deliveryDetailsRs = ps.executeQuery();

            // Insert the delivery details into a list of DeliveryData objects
            while (deliveryDetailsRs.next()) {
                String location = deliveryDetailsRs.getString("Location");
                String destination = deliveryDetailsRs.getString("Destination");
                int deliveryDate = deliveryDetailsRs.getInt("DeliveryDate");
                System.out.println("Printing out the details " + "Location " + location + "destination " + "Date " + deliveryDate);
                DeliveryData delivery = new DeliveryData(location, destination, deliveryDate);
                dd.add(delivery);
            }
        } catch (SQLException e) {
            System.err.println("Error: " + e.getMessage());
        } catch (ClassNotFoundException ex) {
            Logger.getLogger(DbConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
        return dd;
    }

// This function retrieves delivery routes for the currently logged-in user
    public static LinkedList<DeliveryRoute> getRoutesForUser() {

        // get the username of the current user
        username = User.getUsername();

        // SQL query to select routes associated with the current user's username
        String SQL_SELECT = "SELECT r.RouteID, r.Distance, r.Types FROM Routes r "
                + "INNER JOIN Users u ON r.UserID = u.UserID "
                + "WHERE u.Username = ?";

        // create a new LinkedList to store the retrieved DeliveryRoute objects
        LinkedList<DeliveryRoute> routes = new LinkedList<>();

        try {
            // check if the connection to the database has already been established
            if (con == null) {
                // load the JDBC driver and establish the connection to the database
                Class.forName("org.sqlite.JDBC");
                con = DriverManager.getConnection("jdbc:sqlite:Routes.db");
                // print success message if the connection is successful
                System.out.println("Connected to the database!");
            }

            // if the connection to the database has failed, print an error message to the console
            if (con == null) {
                System.err.println("Failed to connect to the database.");
            }

            // prepare the SQL statement using the SQL query and the username of the current user
            PreparedStatement ps = con.prepareStatement(SQL_SELECT);
            ps.setString(1, username);

            // execute the SQL query and store the results in a ResultSet object
            rs = ps.executeQuery();

            // loop through the ResultSet and create new DeliveryRoute objects from the retrieved data
            while (rs.next()) {
                int routeId = rs.getInt("RouteID");
                int distance = rs.getInt("Distance");
                int type = rs.getInt("Types");
                DeliveryRoute route = new DeliveryRoute(routeId, distance, type);
                // add the newly created DeliveryRoute object to the LinkedList
                routes.add(route);
                // print a success message to the console
                System.out.println("THE ROUTES LINKED LIST IS CREATED SUCCESSFULLY!");
            }

        } catch (SQLException | ClassNotFoundException e) {
            // print any SQLException or ClassNotFoundException that occurs during the execution of this function to the console
            e.printStackTrace();
        }

        // return the LinkedList of DeliveryRoute objects
        return routes;
    }

    // This function takes a routeId as input and returns an integer value representing the delivery date for that route.
    public static int getDateForRoute(int routeId) {
        // SQL query to get the delivery date for a particular route from the database.
        String sql = "SELECT Deliveries.DeliveryID, DeliveryType.DeliveryDate FROM Deliveries "
                + "INNER JOIN DeliveryType ON Deliveries.DeliveryID = DeliveryType.DeliveryID "
                + "WHERE RouteID = ?";
        // Initialize the delivery date to 0.
        int deliveryDate = 0;
        try {
            // Check if a connection to the database has been established, and if not, establish one.
            if (con == null) {
                Class.forName("org.sqlite.JDBC");
                con = DriverManager.getConnection("jdbc:sqlite:Routes.db");
                System.out.println("Connected to the database!");
            }
            // If the connection is still null, print an error message.
            if (con == null) {
                System.err.println("Failed to connect to the database.");
            }
            // Prepare the SQL statement for execution.
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, routeId);
            // Execute the query and get the results.
            rs = ps.executeQuery();
            // If there are any results, retrieve the delivery date from the first row of the result set.
            if (rs.next()) {
                deliveryDate = rs.getInt("DeliveryDate");
                System.out.println("The delivery date is: " + deliveryDate);
            }
        } catch (SQLException | ClassNotFoundException e) {
            // Print the stack trace if an exception occurs.
            e.printStackTrace();
        }
        // Return the delivery date.
        return deliveryDate;
    }

    // This function inserts a new user into the "Users" table in the "Deliveries" database.
    static void insert_user(String Name, String Surname, String Username, String Password, String Email) {
        try {
            // If the connection to the database has not been established, establish it
            if (con == null) {
                Class.forName("org.sqlite.JDBC");
                con = DriverManager.getConnection("jdbc:sqlite:Deliveries.db");
                System.out.println("Connected!");
            }

            // If the connection is still not established, print an error message and return
            if (con == null) {
                System.err.println("failed to connect to database");
                return;
            }

            // Prepare the SQL statement to insert a new user with the given information
            String sql = "INSERT INTO Users (Name, Surname, Username, Password, Email) VALUES(?,?,?,?,?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, Name);
            ps.setString(2, Surname);
            ps.setString(3, Username);
            ps.setString(4, Password);
            ps.setString(5, Email);

            // Execute the prepared statement to insert the new user into the "Users" table
            ps.execute();
            System.out.println("Data has been inserted into Users table!");

        } catch (SQLException e) {
            // If there is a SQL exception, print the exception message
            System.out.println(e.toString());
        } catch (ClassNotFoundException ex) {
            // If there is a class not found exception, log the exception
            Logger.getLogger(DbConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    public static void main(String[] args) {
        connect();
    }
}
