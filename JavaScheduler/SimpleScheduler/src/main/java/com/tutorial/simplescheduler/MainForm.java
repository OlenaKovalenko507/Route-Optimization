/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.tutorial.simplescheduler;


import com.mindfusion.common.DateTime;
import com.mindfusion.scheduling.Calendar;
import com.mindfusion.scheduling.CalendarView;
import com.mindfusion.scheduling.ThemeType;
import java.awt.BorderLayout;
import javax.swing.*;
import static javax.swing.JFrame.EXIT_ON_CLOSE;


public class MainForm extends JFrame {

     public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                MainForm window = null;
                try {
                    window = new MainForm();
                    window.setVisible(true);
                } catch (Exception exp) {
                }
            }
        });
    }

    protected MainForm() {
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(600, 400);
        setTitle("Gradle Scheduling Library: Appointment Forms");

        calendar = new Calendar();
        calendar.beginInit();
        calendar.setTheme(ThemeType.Light);
        calendar.setCurrentView(CalendarView.SingleMonth);
        calendar.getMonthSettings().getDaySettings().setShowToday(true);
        calendar.setDate(new DateTime(2022, 1, 1));
        calendar.setEndDate(new DateTime(2022, 1, 31));

        calendar.setEnableDragCreate(true);

        calendar.endInit();

        getContentPane().add(calendar, BorderLayout.CENTER);
    }

    private Calendar calendar;
    private static final long serialVersionUID = 1L;
}
