/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ia_project;

import com.mindfusion.common.DateTime;
import com.mindfusion.scheduling.Calendar;
import com.mindfusion.scheduling.CalendarView;
import com.mindfusion.scheduling.ThemeType;
import com.mindfusion.scheduling.model.Appointment;
import static ia_project.DeliveryPage.Routes;
import java.awt.BorderLayout;
import static java.awt.BorderLayout.AFTER_LAST_LINE;
import java.awt.Button;
import java.io.FileWriter;
import java.io.IOException;
import java.awt.Dimension;
import java.awt.TextField;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.LinkedList;
import javax.swing.*;
import static javax.swing.JFrame.EXIT_ON_CLOSE;

public class Schedule extends javax.swing.JFrame {

    // Private fields of the Schedule class
    private Calendar calendar; // A calendar to display the schedule
    private Button button; // A button to generate the schedule
    private Button button1; // A button to go back
    private Button button2; // A button to export the schedule to CSV
    private Button button3; // A button to show the delivery routes
    private LinkedList<String> csv = new LinkedList<String>(); // A list to store CSV data
    private LinkedList<DeliveryRoute> routes = new LinkedList<DeliveryRoute>(); // A list to store delivery routes
    private String location; // The location of a delivery
    private String destination; // The destination of a delivery
    private static final long serialVersionUID = 1L; // The serialVersionUID for serializing the object
    private int date; // The date of a delivery

    int year; // The year of a delivery
    int month; // The month of a delivery
    int day; // The day of a delivery

    public static void main(String[] args) {
        // Main method to create and show a Schedule window
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                Schedule window = null;
                try {
                    window = new Schedule();
                    window.setVisible(true);
                    window.setLayout(null);
                } catch (Exception exp) {
                }
            }
        });
    }

    public void updateProgress() {
        // A method to update the calendar with delivery events
        calendar.getSchedule().getItems().clear(); // Clear the calendar before adding new events
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                DbConnection.getDeliveryDetails(); // Get delivery details from the database
                System.err.println("updateProgress: size of list = " + DbConnection.dd.size()); // Print the size of the delivery list
                for (int i = DbConnection.dd.size() - 1; i >= 0; i--) { // Loop through the delivery list in reverse order
                    DeliveryData Delivery = DbConnection.dd.get(i); // Get a delivery from the list
                    date = Delivery.getDate(); // Get the delivery date
                    year = date / 10000; // Extract the year from the date
                    month = date / 100 % 100; // Extract the month from the date
                    day = date % 100; // Extract the day from the date
                    System.out.println(year);
                    System.out.println(month);
                    System.out.println(day);
                    com.mindfusion.common.DateTime Date = new DateTime(year, month, day); // Create a DateTime object for the delivery date
                    Appointment deliveryevt = new Appointment(); // Create a new appointment for the delivery event
                    deliveryevt.setStartTime(Date); // Set the start time of the appointment to the delivery date
                    deliveryevt.setEndTime(Date); // Set the end time of the appointment to the delivery date
                    location = Delivery.getLocation(); // Get the delivery location
                    csv.add(location); // Add the location to the CSV list
                    destination = Delivery.getDestination(); // Get the delivery destination
                    csv.add(destination); // Add the destination to the CSV list
                    deliveryevt.setHeaderText(location + destination); // Set the header text of the appointment to the location and destination of the delivery
                    calendar.getSchedule().getItems().add(deliveryevt); // Add the appointment to the calendar
                }
                // Get the first visible date of the calendar and assign it to the DateTime variable firstDate
                com.mindfusion.common.DateTime firstDate = calendar.getFirstVisibleDate();

                // Add one day to the firstDate and store it in the DateTime variable oneWeek
                com.mindfusion.common.DateTime oneWeek = firstDate.addDays(1);

                // Create a new Appointment object and set its start time to the firstDate and end time to oneWeek
                Appointment app = new Appointment();
                app.setStartTime(firstDate);
                app.setEndTime(oneWeek);
                app.setHeaderText("The Calendar is updated");

                // Add the new appointment to the calendar's Schedule item collection
                calendar.getSchedule().getItems().add(app);

                // Create a new DateTime object and assign the date January 2nd, 2023 to the variable secondDate
                com.mindfusion.common.DateTime secondDate = new DateTime(2023, 1, 2);

                // Add one day to the secondDate and store it in the DateTime variable oneWeek1
                com.mindfusion.common.DateTime oneWeek1 = secondDate.addDays(1);

                // Create a new Appointment object and set its start time to the secondDate and end time to 3 days later
                Appointment app1 = new Appointment();
                app1.setStartTime(new DateTime(2023, 1, 2));
                app1.setEndTime(new DateTime(2023, 1, 5));
                app1.setHeaderText("An Event");

                // Add the new appointment to the calendar's Schedule item collection
                calendar.getSchedule().getItems().add(app1);
            }
        });
    }

    private void showRoutes() {
        calendar.getSchedule().getItems().clear(); // Clear items on the calendar's schedule
        routes = DbConnection.getRoutesForUser(); // Retrieve delivery routes for the user from the database
        Collections.sort(routes, new DeliveryComp()); // Sort the list of delivery routes in reverse order of delivery dates using the DeliveryComp comparator class
        System.out.println("THE COLLECTION IS SORTED!"); // Print message indicating the collection is sorted
        SwingUtilities.invokeLater(new Runnable() { // Create a new thread to update the calendar
            public void run() {
                calendar.getSchedule().getItems().clear(); // Clear items on the calendar's schedule
                for (int i = routes.size() - 1; i >= 0; i--) { // Loop through the list of delivery routes in reverse order
                    DeliveryRoute route = routes.get(i); // Get the delivery route at the current index
                    int routeID = route.getRouteID(); // Get the route ID of the current delivery route
                    int d = DbConnection.getDateForRoute(routeID); // Get the delivery date for the current delivery route from the database
                    year = d / 10000; // Extract the year from the delivery date
                    month = d / 100 % 100; // Extract the month from the delivery date
                    day = d % 100; // Extract the day from the delivery date
                    com.mindfusion.common.DateTime Date = new DateTime(year, month, day); // Create a new DateTime object with the delivery date
                    Appointment deliveryevt = new Appointment(); // Create a new appointment for the delivery event
                    deliveryevt.setStartTime(Date); // Set the start time of the appointment to the delivery date
                    deliveryevt.setEndTime(Date); // Set the end time of the appointment to the delivery date
                    String rID = Integer.toString(route.getRouteID()); // Convert the route ID to a string
                    deliveryevt.setHeaderText("Route ID: " + rID); // Set the header text of the appointment to the route ID
                    calendar.getSchedule().getItems().add(deliveryevt); // Add the delivery event appointment to the calendar's schedule
                }
                com.mindfusion.common.DateTime firstDate = calendar.getFirstVisibleDate(); // Get the first visible date on the calendar
                com.mindfusion.common.DateTime oneWeek = firstDate.addDays(1); // Add one day to the first visible date to get the end time of the "The Calendar is updated" appointment
                Appointment app = new Appointment(); // Create a new appointment to indicate that the calendar has been updated
                app.setStartTime(firstDate); // Set the start time of the appointment to the first visible date
                app.setEndTime(oneWeek); // Set the end time of the appointment to one week after the first visible date
                app.setHeaderText("The Calendar is updated"); // Set the header text of the appointment to "The Calendar is updated"
                calendar.getSchedule().getItems().add(app); // Add the appointment to the calendar's schedule
            }
        });
    }

    // This is a protected method named Schedule, it initializes the GUI layout and components
    // and sets their properties and behavior.
    protected Schedule() {
        // Sets the default close operation of the window to exit the application.
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        // Sets the size of the window to 1000 x 800 pixels.
        setSize(1000, 800);
        // Sets the title of the window.
        setTitle("Gradle Scheduling Library: Appointment Forms");
        // Instantiates a new Calendar object and creates four Button objects.
        calendar = new Calendar();
        button = new Button();
        button1 = new Button();
        button2 = new Button();
        button3 = new Button();

        // Sets the label of button1 to "Go back".
        button1.setLabel("Go back");
        // Sets the label of button2 to "Export to CSV".
        button2.setLabel("Export to CSV");
        // Sets the label of button3 to "Show routes".
        button3.setLabel("Show routes");

        // Adds an ActionListener to button2 that calls the exportToCSV() method when it is clicked.
        button2.addActionListener(e -> exportToCSV());
        // Adds an ActionListener to button that calls buttonListener when it is clicked.
        button.addActionListener(buttonListener);
        // Adds an ActionListener to button1 that calls buttonListener when it is clicked.
        button1.addActionListener(buttonListener);
        // Adds an ActionListener to button3 that calls buttonListener when it is clicked.
        button3.addActionListener(buttonListener);

        // Calls the doLayout method of button to layout the button.
        button.doLayout();
        // Sets the visibility of button, button1, button2, and button3 to true.
        button.setVisible(true);
        button1.setVisible(true);
        button2.setVisible(true);
        button3.setVisible(true);

        // Sets the bounds of button to (50, 100) with a width of 95 pixels and height of 30 pixels.
        button.setBounds(50, 100, 95, 30);
        // Sets the preferred size of button to a width of 20 pixels and height of 25 pixels.
        button.setPreferredSize(new Dimension(20, 25));

        // Adds the four buttons to the calendar object.
        calendar.add(button);
        calendar.add(button2);
        calendar.add(button3);

        // Calls the beginInit method of calendar to begin the initialization process.
        calendar.beginInit();
        // Sets the theme of the calendar to Light.
        calendar.setTheme(ThemeType.Light);
        // Sets the current view of the calendar to SingleMonth.
        calendar.setCurrentView(CalendarView.SingleMonth);
        // Sets the showToday property of the daySettings of the monthSettings of calendar to true.
        calendar.getMonthSettings().getDaySettings().setShowToday(true);
        // Gets the current date and time and sets the date property of calendar to it.
        LocalDateTime Dateone = LocalDateTime.now();
        calendar.setDate(DateTime.now());
        // Sets the end date of calendar to January 31, 2030.
        calendar.setEndDate(new DateTime(2030, 1, 31));
        // Enables the drag and create feature of calendar.
        calendar.setEnableDragCreate(true);
        // Calls the endInit method of calendar to end the initialization process.
        calendar.endInit();

        // Adds the calendar and the four buttons to the content pane of the window.
        getContentPane().add(calendar, BorderLayout.CENTER);
        getContentPane().add(button1, BorderLayout.BEFORE_FIRST_LINE);
        getContentPane().add(button, BorderLayout.AFTER_LAST_LINE);
        getContentPane().add(button2, BorderLayout.AFTER_LINE_ENDS);
        getContentPane().add(button3, BorderLayout.BEFORE_LINE_BEGINS);
    }
    ActionListener buttonListener = new ActionListener() {
        public void actionPerformed(ActionEvent e) {
            // This line will print a message to the console when the button is clicked, and include information about the event that triggered it.
            System.out.println("I just got clicked with event " + e.toString());
            // This if statement will check which button was clicked and call the appropriate method.
            // If the first button was clicked, it will print a message to the console and call the updateProgress() method.
            // If the second button was clicked, it will print a message to the console, create a new Homepage object, make it visible, and hide the current object.
            // If the third button was clicked, it will call the showRoutes() method.
            if (e.getSource() == button) {
                System.out.println("Clicked");
                updateProgress();
            } else if (e.getSource() == button1) {
                System.out.println("I just got clicked with event " + e.toString());
                Homepage home = new Homepage();
                home.setVisible(true);
                setVisible(false);
            } else if (e.getSource() == button3) {
                showRoutes();
            }
        }
    };

    // This method will export data to a CSV file.
    private void exportToCSV() {
        // Get the delivery details from the database and store them in a linked list
        LinkedList<DeliveryData> dd = DbConnection.getDeliveryDetails();

        // Print the size of the linked list to the console
        System.out.print("The size of the linked list" + dd.size());

        try {
            // Create a new FileWriter object with the filename "form_data.csv" and set the second parameter to "false" to clear the data in the file before writing to it
            FileWriter writer = new FileWriter("form_data.csv", false);

            // Write the headers to the CSV file
            writer.append("Location");
            writer.append(",");
            writer.append("Destination");
            writer.append(",");
            writer.append("Delivery Date");
            writer.append("\n");

            // Loop through the delivery data in the linked list
            for (DeliveryData deliveryData : dd) {

                // Get the location, date, and destination from the delivery data
                String location = deliveryData.getLocation();
                int date = deliveryData.getDate();
                String dateString = Integer.toString(date);
                String destination = deliveryData.getDestination();

                // Write the data to the CSV file
                writer.append(location);
                writer.append(",");
                writer.append(destination);
                writer.append(",");
                writer.append(dateString);
                writer.append("\n");
            }

            // Flush and close the FileWriter object
            writer.flush();
            writer.close();

            // Show a success message to the user
            JOptionPane.showMessageDialog(null, "Data exported successfully to form_data.csv");

        } catch (IOException ex) {
            // Show an error message to the user if there is an exception
            JOptionPane.showMessageDialog(null, "Error exporting data: " + ex.getMessage());
        }
    }

    private void initComponents() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}
