package com.library.system;

import javax.swing.SwingUtilities;

public class LibrarySystem {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LoginPage loginpage = new LoginPage();
            loginpage.setVisible(true);
        });
    }
}
