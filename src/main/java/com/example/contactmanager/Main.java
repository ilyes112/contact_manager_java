package com.example.contactmanager;

import com.example.contactmanager.controller.ContactController;
import com.example.contactmanager.model.ContactDAO;
import com.example.contactmanager.view.MainFrame;

import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            new ContactController(frame, new ContactDAO());
            frame.setVisible(true);
        });
    }
}