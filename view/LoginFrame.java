package LibrarySystem.view;

import LibrarySystem.controller.AffichageController;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginFrame extends JFrame {

    private final AffichageController controleur;

    public LoginFrame(AffichageController controleur) {
        this.controleur = controleur;

        setTitle("Authentification");
        setSize(400, 250);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel formPanel = new JPanel(new GridLayout(4, 1, 6, 6));
        formPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JTextField txtUser = new JTextField();
        JPasswordField txtPin = new JPasswordField();
        JButton btnLogin = new JButton("Se connecter");

        formPanel.add(new JLabel("Numéro de compte :"));
        formPanel.add(txtUser);
        formPanel.add(new JLabel("NIP :"));
        formPanel.add(txtPin);

        btnLogin.addActionListener(e -> {
            String compte = txtUser.getText().trim();
            String pin = new String(txtPin.getPassword());
            controleur.ConnecterUsager(compte, pin, this);
        });

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setBorder(new EmptyBorder(10, 15, 15, 15));
        buttonPanel.add(btnLogin);

        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        setVisible(true);
    }
}
