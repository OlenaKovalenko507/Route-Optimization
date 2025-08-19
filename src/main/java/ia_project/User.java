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
public class User {
    // Encapsulating sensitive data of the user
    private static String username;
    private static String password;
    
    public User (String u, String p) {
        // Constructor to set the username and password
        username = u; 
        password = p; 
    }
    
    public static String getPassword() {
        // Getter method to retrieve the password
        return password;
    }
    
    public static String getUsername() {
        // Getter method to retrieve the username
        return username;
    }
    
    public static void setUsername(String u) {
        // Setter method to change the username
        username = u;
    }
}



