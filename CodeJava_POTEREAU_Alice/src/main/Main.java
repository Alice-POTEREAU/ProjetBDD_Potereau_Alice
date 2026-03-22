package main;

import javax.swing.SwingUtilities;

import Interface.GestionHop;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new GestionHop();
        });
    }

}
