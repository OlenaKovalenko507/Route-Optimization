/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ia_project;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class ReadTextFile {

    public static void main(String[] args) {

    }

    public static String getAPI() {
        // The name of the file to open
        String fileName = "InsertAPI.txt";

        // This will reference one line at a time
        String line = null;

        try {
            // FileReader reads text files in the default encoding
            FileReader fileReader
                    = new FileReader(fileName);

            // Always wrap FileReader in BufferedReader
            BufferedReader bufferedReader
                    = new BufferedReader(fileReader);

            while ((line = bufferedReader.readLine()) != null) {
                return (line); 
            }

            // Always close files
            bufferedReader.close();
        } catch (IOException ex) {
            System.out.println(
                    "Error reading file '"
                    + fileName + "'");
            // ex.printStackTrace();
        }
        return (line); 
    }
}
