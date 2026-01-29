package LibrarySystem.view;

import LibrarySystem.controller.AffichageController;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class AccueilFrame extends JFrame {

    private final AffichageController controleur;

    public AccueilFrame(AffichageController controleur) {
        this.controleur = controleur;
        setTitle("Borne de prêt – Accueil");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Bienvenue à la borne de prêt", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));

        JButton btnStart = new JButton("Commencer");
        btnStart.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 16));

        btnStart.addActionListener(e -> controleur.afficherLogin(this));

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(title, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setBorder(new EmptyBorder(10, 0, 0, 0));
        buttonPanel.add(btnStart);

        panel.add(centerPanel, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        add(panel);
        setVisible(true);
    }
}
