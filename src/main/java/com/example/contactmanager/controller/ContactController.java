package com.example.contactmanager.controller;

import com.example.contactmanager.model.Contact;
import com.example.contactmanager.model.ContactDAO;
import com.example.contactmanager.view.MainFrame;

import java.sql.SQLException;

public class ContactController {

    private final MainFrame view;
    private final ContactDAO dao;

    public ContactController(MainFrame view, ContactDAO dao) {
        this.view = view;
        this.dao = dao;

        view.getRefreshButton().addActionListener(e -> loadContacts());
        view.getAddButton().addActionListener(e -> addContact());
        view.getUpdateButton().addActionListener(e -> updatePhone());
        view.getDeleteButton().addActionListener(e -> deleteContact());

        loadContacts();
    }

    private void loadContacts() {
        try {
            view.setContacts(dao.findAllContacts());
        } catch (SQLException ex) {
            view.showError("Could not load contacts:\n" + ex.getMessage());
        }
    }

    private void addContact() {
        Contact c = view.getNewContact();
        if (c == null) return;
        try {
            dao.addContact(c);
            view.clearAddForm();
            loadContacts();
        } catch (SQLException ex) {
            view.showError("Could not add contact:\n" + ex.getMessage());
        }
    }

    private void updatePhone() {
        String oldPhone = view.getSelectedPhone();
        String newPhone = view.getNewPhoneValue();
        if (oldPhone == null) return;
        if (newPhone.isEmpty()) {
            view.showError("Enter the new phone number.");
            return;
        }
        if (newPhone.equals(oldPhone)) return;
        try {
            dao.updatePhoneNumber(Long.valueOf(oldPhone), newPhone);
            loadContacts();
        } catch (SQLException ex) {
            view.showError("Could not update phone:\n" + ex.getMessage());
        }
    }

    private void deleteContact() {
        String phone = view.getSelectedPhone();
        if (phone == null) return;
        if (!view.confirmDelete(view.getSelectedName())) return;
        try {
            dao.deleteContact(phone);
            loadContacts();
        } catch (SQLException ex) {
            view.showError("Could not delete contact:\n" + ex.getMessage());
        }
    }
}