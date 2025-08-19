package ia_project;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
/*
Hashes a given password using the MD5 algorithm and returns the hashed password as a string.
Returns the hashed password as a string of hexadecimal characters.
*/
public class PasswordHashing {

    public static void main(String[] args) {
        // Test the doHashing method by printing the hashed result of a sample password
        System.out.println(doHashing("12345678"));
    }

    public static String doHashing(String password) {
        try {
            // Create an instance of the MD5 message digest algorithm
            MessageDigest messageDigest = MessageDigest.getInstance("MD5");
            // Update the digest with the bytes of the password
            messageDigest.update(password.getBytes());
            // Get the digest result as a byte array
            byte[] resultByteArray = messageDigest.digest();
            // Convert the result byte array to a string of hexadecimal characters
            StringBuilder sb = new StringBuilder();
            for (byte b : resultByteArray) {
                sb.append(String.format("%02x", b));
            }
            // Return the hashed password as a string
            return sb.toString();

        } catch (NoSuchAlgorithmException e) {
            // Handle any exceptions that occur during the hashing process
            e.printStackTrace();
        }
        // Return an empty string if hashing fails
        return "";
    }

}
